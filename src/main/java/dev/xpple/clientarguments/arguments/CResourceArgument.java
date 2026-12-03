package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.xpple.clientarguments.ClientArguments;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.timeline.Timeline;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class CResourceArgument<T> implements ArgumentType<Holder.Reference<T>> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012");
    private static final DynamicCommandExceptionType NOT_SUMMONABLE_EXCEPTION = new DynamicCommandExceptionType(id -> Component.translatableEscape("entity.not_summonable", id));
    public static final Dynamic2CommandExceptionType NOT_FOUND_EXCEPTION = new Dynamic2CommandExceptionType((element, type) -> Component.translatableEscape("argument.resource.not_found", element, type));
    public static final Dynamic3CommandExceptionType INVALID_TYPE_EXCEPTION = new Dynamic3CommandExceptionType((element, type, expectedType) -> Component.translatableEscape("argument.resource.invalid_type", element, type, expectedType));
    final ResourceKey<? extends Registry<T>> registryRef;

    public CResourceArgument(ResourceKey<? extends Registry<T>> registryRef) {
        this.registryRef = registryRef;
    }

    public static <T> CResourceArgument<T> resource(ResourceKey<? extends Registry<T>> registryRef) {
        return new CResourceArgument<>(registryRef);
    }

    @SuppressWarnings("unchecked")
    public static <T> Holder.Reference<T> getResource(final CommandContext<FabricClientCommandSource> context, final String name, ResourceKey<Registry<T>> registryRef) throws CommandSyntaxException {
        Holder.Reference<T> reference = (Holder.Reference<T>) context.getArgument(name, Holder.Reference.class);
        ResourceKey<?> resourceKey = reference.key();
        if (!resourceKey.isFor(registryRef)) {
            throw INVALID_TYPE_EXCEPTION.create(resourceKey.identifier(), resourceKey.registry(), registryRef.identifier());
        }
        return reference;
    }

    public static Holder.Reference<Attribute> getEntityAttribute(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.ATTRIBUTE);
    }

    public static Holder.Reference<EntityType<?>> getSummonableEntityType(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        Holder.Reference<EntityType<?>> reference = getResource(context, name, Registries.ENTITY_TYPE);
        if (!reference.value().canSummon()) {
            throw NOT_SUMMONABLE_EXCEPTION.create(reference.key().identifier().toString());
        }
        return reference;
    }

    public static Holder.Reference<MobEffect> getStatusEffect(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.MOB_EFFECT);
    }

    public static Holder.Reference<Enchantment> getEnchantment(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.ENCHANTMENT);
    }

    public static Holder.Reference<WorldClock> getClock(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.WORLD_CLOCK);
    }

    public static Holder.Reference<Timeline> getTimeline(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.TIMELINE);
    }

    public static Holder.Reference<Structure> getStructure(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.STRUCTURE);
    }

    public static Holder.Reference<StructureTemplatePool> getStructureTemplatePool(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.TEMPLATE_POOL);
    }

    public static Holder.Reference<Advancement> getAdvancement(final CommandContext<FabricClientCommandSource> context, final String name) throws CommandSyntaxException {
        return getResource(context, name, Registries.ADVANCEMENT);
    }

    @Override
    public Holder.Reference<T> parse(final StringReader stringReader) throws CommandSyntaxException {
        return this.parse(stringReader, CommandBox.grabParseContext());
    }

    @Override
    public <S> Holder.Reference<T> parse(final StringReader stringReader, final S source) throws CommandSyntaxException {
        ParseContext context = ClientArguments.toParseContext(source);
        Identifier id = Identifier.read(stringReader);
        ResourceKey<T> resourceKey = ResourceKey.create(this.registryRef, id);
        return context.holderGetters()
            .get(resourceKey)
            .orElseThrow(() -> NOT_FOUND_EXCEPTION.createWithContext(stringReader, id, this.registryRef.identifier()));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        SuggestionContext suggestionContext = ClientArguments.toSuggestionContext(context.getSource());
        return suggestionContext.suggestRegistryElements(context, this.registryRef, SuggestionContext.ElementSuggestionType.ELEMENTS, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
