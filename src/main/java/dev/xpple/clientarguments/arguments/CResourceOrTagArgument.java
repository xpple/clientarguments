package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.datafixers.util.Either;
import dev.xpple.clientarguments.ClientArguments;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

public class CResourceOrTagArgument<T> implements ArgumentType<CResourceOrTagArgument.Result<T>> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012", "#skeletons", "#minecraft:skeletons");
    private static final Dynamic2CommandExceptionType NOT_FOUND_EXCEPTION = new Dynamic2CommandExceptionType((tag, type) -> Component.translatableEscape("argument.resource_tag.not_found", tag, type));
    private static final Dynamic3CommandExceptionType WRONG_TYPE_EXCEPTION = new Dynamic3CommandExceptionType((tag, type, expectedType) -> Component.translatableEscape("argument.resource_tag.invalid_type", tag, type, expectedType));
    final ResourceKey<? extends Registry<T>> registryRef;

    public CResourceOrTagArgument(ResourceKey<? extends Registry<T>> registryRef) {
        this.registryRef = registryRef;
    }

    public static <T> CResourceOrTagArgument<T> resourceOrTag(ResourceKey<? extends Registry<T>> registryRef) {
        return new CResourceOrTagArgument<>(registryRef);
    }

    public static <T> Result<T> getResourceOrTag(final CommandContext<FabricClientCommandSource> context, final String name, final ResourceKey<Registry<T>> registryRef) throws CommandSyntaxException {
        Result<?> result = context.getArgument(name, Result.class);
        Optional<Result<T>> optional = result.tryCast(registryRef);
        return optional.orElseThrow(() -> result.getEntry().map(entry -> {
            ResourceKey<?> resourceKey2 = entry.key();
            return CResourceArgument.INVALID_TYPE_EXCEPTION.create(resourceKey2.identifier(), resourceKey2.registry(), registryRef.identifier());
        }, entryList -> {
            TagKey<?> tagKey = entryList.key();
            return WRONG_TYPE_EXCEPTION.create(tagKey.location(), tagKey.registry(), registryRef.identifier());
        }));
    }

    @Override
    public Result<T> parse(final StringReader stringReader) throws CommandSyntaxException {
        return this.parse(stringReader, CommandBox.grabParseContext());
    }

    @Override
    public <S> Result<T> parse(final StringReader stringReader, final S source) throws CommandSyntaxException {
        ParseContext context = ClientArguments.toParseContext(source);
        if (stringReader.canRead() && stringReader.peek() == CEntitySelectorParser.SYNTAX_TAG) {
            int i = stringReader.getCursor();

            try {
                stringReader.skip();
                Identifier id = Identifier.read(stringReader);
                TagKey<T> tagKey = TagKey.create(this.registryRef, id);
                HolderSet.Named<T> named = context.holderGetters()
                    .get(tagKey)
                    .orElseThrow(() -> NOT_FOUND_EXCEPTION.createWithContext(stringReader, id, this.registryRef.identifier()));
                return new TagBased<>(named);
            } catch (CommandSyntaxException var6) {
                stringReader.setCursor(i);
                throw var6;
            }
        } else {
            Identifier id = Identifier.read(stringReader);
            ResourceKey<T> resourceKey = ResourceKey.create(this.registryRef, id);
            Holder.Reference<T> reference = context.holderGetters()
                .get(resourceKey)
                .orElseThrow(() -> CResourceArgument.NOT_FOUND_EXCEPTION.createWithContext(stringReader, id, this.registryRef.identifier()));
            return new EntryBased<>(reference);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        SuggestionContext suggestionContext = ClientArguments.toSuggestionContext(context.getSource());
        return suggestionContext.suggestRegistryElements(context, this.registryRef, SuggestionContext.ElementSuggestionType.ALL, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    record EntryBased<T>(Holder.Reference<T> value) implements Result<T> {
        @Override
        public Either<Holder.Reference<T>, HolderSet.Named<T>> getEntry() {
            return Either.left(this.value);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <E> Optional<Result<E>> tryCast(ResourceKey<? extends Registry<E>> registryRef) {
            return this.value.key().isFor(registryRef) ? Optional.of((Result<E>) this) : Optional.empty();
        }

        public boolean test(Holder<T> registryEntry) {
            return registryEntry.equals(this.value);
        }

        @Override
        public String asString() {
            return this.value.key().identifier().toString();
        }
    }

    public interface Result<T> extends Predicate<Holder<T>> {
        Either<Holder.Reference<T>, HolderSet.Named<T>> getEntry();

        <E> Optional<Result<E>> tryCast(ResourceKey<? extends Registry<E>> registryRef);

        String asString();
    }

    record TagBased<T>(HolderSet.Named<T> tag) implements Result<T> {
        @Override
        public Either<Holder.Reference<T>, HolderSet.Named<T>> getEntry() {
            return Either.right(this.tag);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <E> Optional<Result<E>> tryCast(ResourceKey<? extends Registry<E>> registryRef) {
            return this.tag.key().isFor(registryRef) ? Optional.of((Result<E>) this) : Optional.empty();
        }

        public boolean test(Holder<T> registryEntry) {
            return this.tag.contains(registryEntry);
        }

        @Override
        public String asString() {
            return "#" + this.tag.key().location();
        }
    }
}
