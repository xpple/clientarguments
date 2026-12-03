package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import dev.xpple.clientarguments.ClientArguments;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;
import net.minecraft.util.parsing.packrat.commands.Grammar;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.Validatable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public abstract class CResourceOrIdArgument<Raw, Value> implements ArgumentType<Value> {
    static final Collection<String> EXAMPLES = List.of("foo", "foo:bar", "012", "{}", "true");
    private final ResourceKey<? extends Registry<Raw>> registryKey;
    private final Codec<Raw> codec;
    private final Grammar<CommandParserState, ResourceOrIdArgument.Result<Raw, Tag>> grammar;

    protected CResourceOrIdArgument(ResourceKey<? extends Registry<Raw>> registryKey, Codec<Raw> codec) {
        this.registryKey = registryKey;
        this.codec = codec;
        this.grammar = ResourceOrIdArgument.createGrammar(registryKey, ResourceOrIdArgument.OPS);
    }

    public static LootTableArgument lootTable(final ContextKeySet contextKeySet) {
        return new LootTableArgument(contextKeySet);
    }

    public static ValidationWrapper<LootTable> getLootTable(final CommandContext<FabricClientCommandSource> context, final String name) {
        return getValidatable(context, name);
    }

    public static LootModifierArgument lootModifier(final ContextKeySet contextKeySet) {
        return new LootModifierArgument(contextKeySet);
    }

    public static ValidationWrapper<LootItemFunction> getLootModifier(final CommandContext<FabricClientCommandSource> context, final String name) {
        return getValidatable(context, name);
    }

    public static LootPredicateArgument lootPredicate(final ContextKeySet contextKeySet) {
        return new LootPredicateArgument(contextKeySet);
    }

    public static ValidationWrapper<LootItemCondition> getLootPredicate(final CommandContext<FabricClientCommandSource> context, final String name) {
        return getValidatable(context, name);
    }

    public static ContextFloatProviderArgument floatProvider(final ContextKeySet contextKeySet) {
        return new ContextFloatProviderArgument(contextKeySet);
    }

    public static ValidationWrapper<ContextFloatProvider> getFloatProvider(final CommandContext<FabricClientCommandSource> context, final String name) {
        return getValidatable(context, name);
    }

    public static ContextIntProviderArgument intProvider(final ContextKeySet contextKeySet) {
        return new ContextIntProviderArgument(contextKeySet);
    }

    public static ValidationWrapper<ContextIntProvider> getIntProvider(final CommandContext<FabricClientCommandSource> context, final String name) {
        return getValidatable(context, name);
    }

    public static FeatureArgument feature() {
        return new FeatureArgument();
    }

    public static Holder<Feature> getFeature(final CommandContext<FabricClientCommandSource> context, final String name) {
        return getHolder(context, name);
    }

    public static DialogArgument dialog() {
        return new DialogArgument();
    }

    public static Holder<Dialog> getDialog(final CommandContext<FabricClientCommandSource> context, final String name) {
        return getHolder(context, name);
    }

    @SuppressWarnings("unchecked")
    private static <T> Holder<T> getHolder(final CommandContext<FabricClientCommandSource> context, final String name) {
        return (Holder<T>) context.getArgument(name, Holder.class);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Validatable> ValidationWrapper<T> getValidatable(final CommandContext<FabricClientCommandSource> context, final String name) {
        return (ValidationWrapper<T>) context.getArgument(name, ValidationWrapper.class);
    }

    @Override
    public Value parse(final StringReader reader) throws CommandSyntaxException {
        return this.parse(reader, CommandBox.grabParseContext());
    }

    @Override
    public <S> Value parse(final StringReader reader, final S source) throws CommandSyntaxException {
        ParseContext context = ClientArguments.toParseContext(source);
        HolderGetter.Provider registries = context.holderGetters();
        CommandParserState state = CommandParserState.simple(reader);
        ResourceOrIdArgument.Result<Raw, Tag> contents = this.grammar.parseForCommands(state);
        Holder<Raw> result = contents.parse(state, registries, ResourceOrIdArgument.OPS, this.codec, registries.lookupOrThrow(this.registryKey));
        return this.convert(context, result);
    }

    protected abstract Value convert(ParseContext context, Holder<Raw> raw) throws CommandSyntaxException;

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        SuggestionContext suggestionContext = ClientArguments.toSuggestionContext(context.getSource());
        return suggestionContext.suggestRegistryElements(context, this.registryKey, SuggestionContext.ElementSuggestionType.ELEMENTS, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static class Simple<T> extends CResourceOrIdArgument<T, Holder<T>> {
        public Simple(final ResourceKey<? extends Registry<T>> registryKey, final Codec<T> codec) {
            super(registryKey, codec);
        }

        @Override
        protected Holder<T> convert(final ParseContext context, final Holder<T> raw) {
            return raw;
        }
    }

    public static class Validated<T extends Validatable> extends CResourceOrIdArgument<T, ValidationWrapper<T>> {
        private final ContextKeySet contextKeySet;

        public Validated(final ResourceKey<? extends Registry<T>> registryKey, final Codec<T> codec, final ContextKeySet contextKeySet) {
            super(registryKey, codec);
            this.contextKeySet = contextKeySet;
        }

        public ContextKeySet contextKeySet() {
            return this.contextKeySet;
        }

        @Override
        protected ValidationWrapper<T> convert(final ParseContext context, final Holder<T> raw) throws CommandSyntaxException {
            return context.getOrCreateValidationWrapper(raw, this.contextKeySet);
        }
    }

    public static class ContextFloatProviderArgument extends Validated<ContextFloatProvider> {
        public ContextFloatProviderArgument(final ContextKeySet contextKeySet) {
            super(Registries.CONTEXT_FLOAT_PROVIDER, ContextFloatProviders.DIRECT_CODEC, contextKeySet);
        }
    }

    public static class ContextIntProviderArgument extends Validated<ContextIntProvider> {
        public ContextIntProviderArgument(final ContextKeySet contextKeySet) {
            super(Registries.CONTEXT_INT_PROVIDER, ContextIntProviders.DIRECT_CODEC, contextKeySet);
        }
    }

    public static class DialogArgument extends Simple<Dialog> {
        public DialogArgument() {
            super(Registries.DIALOG, Dialog.DIRECT_CODEC);
        }
    }

    public static class FeatureArgument extends Simple<Feature> {
        public FeatureArgument() {
            super(Registries.FEATURE, Feature.DIRECT_CODEC);
        }
    }

    public static class LootPredicateArgument extends Validated<LootItemCondition> {
        public LootPredicateArgument(final ContextKeySet contextKeySet) {
            super(Registries.PREDICATE, LootItemCondition.DIRECT_CODEC, contextKeySet);
        }
    }

    public static class LootModifierArgument extends Validated<LootItemFunction> {
        public LootModifierArgument(final ContextKeySet contextKeySet) {
            super(Registries.ITEM_MODIFIER, LootItemFunctions.DIRECT_CODEC, contextKeySet);
        }
    }

    public static class LootTableArgument extends Validated<LootTable> {
        public LootTableArgument(final ContextKeySet contextKeySet) {
            super(Registries.LOOT_TABLE, LootTable.DIRECT_CODEC, contextKeySet);
        }
    }
}
