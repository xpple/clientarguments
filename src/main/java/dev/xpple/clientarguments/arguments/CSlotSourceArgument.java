package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.xpple.clientarguments.ClientArguments;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;
import net.minecraft.world.item.slot.RangeSlotSource;
import net.minecraft.world.item.slot.SlotSource;
import net.minecraft.world.item.slot.SlotSources;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class CSlotSourceArgument implements ArgumentType<CSlotSourceArgument.Result> {
    private static final Collection<String> EXAMPLES = Util.join(CResourceOrIdArgument.EXAMPLES, CSlotsArgument.EXAMPLES);
    private final CResourceOrIdArgument.Validated<SlotSource> holderArgument;

    private CSlotSourceArgument(final ContextKeySet contextKeySet) {
        this.holderArgument = new CResourceOrIdArgument.Validated<>(Registries.SLOT_SOURCE, SlotSources.DIRECT_CODEC, contextKeySet);
    }

    public static CSlotSourceArgument slotSource(final ContextKeySet contextKeySet) {
        return new CSlotSourceArgument(contextKeySet);
    }

    public static CSlotSourceArgument.Result getSlotSource(final CommandContext<FabricClientCommandSource> context, final String name) {
        return context.getArgument(name, Result.class);
    }

    @Override
    public CSlotSourceArgument.Result parse(final StringReader reader) throws CommandSyntaxException {
        return this.parse(reader, CommandBox.grabParseContext());
    }

    @Override
    public <S> CSlotSourceArgument.Result parse(final StringReader reader, final S source) throws CommandSyntaxException {
        ParseContext context = ClientArguments.toParseContext(source);
        int start = reader.getCursor();
        SlotRange slotRange = SlotRanges.tryRead(reader);
        if (slotRange != null) {
            ValidationWrapper<SlotSource> value = context.getOrCreateValidationWrapper(Holder.direct(RangeSlotSource.slotRange(slotRange)), this.holderArgument.contextKeySet());
            return new CSlotSourceArgument.Result(value, Optional.of(slotRange));
        }

        reader.setCursor(start);
        return new CSlotSourceArgument.Result(this.holderArgument.parse(reader, context), Optional.empty());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        ClientArguments.toSuggestionContext(context.getSource());
        SuggestionsBuilder sub = builder.restart();
        SuggestionContext.suggest(SlotRanges.allNames(), sub);
        builder.add(sub);
        return this.holderArgument.listSuggestions(context, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public record Result(ValidationWrapper<SlotSource> value, Optional<SlotRange> originalSlotRange) {
        public Optional<String> name() {
            return this.originalSlotRange.isPresent() ? this.originalSlotRange.map(StringRepresentable::getSerializedName) : this.value.getRegisteredNameIfPresent();
        }
    }
}
