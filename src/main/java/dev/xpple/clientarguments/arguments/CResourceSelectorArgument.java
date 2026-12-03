package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.xpple.clientarguments.ClientArguments;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.apache.commons.io.FilenameUtils;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CResourceSelectorArgument<T> implements ArgumentType<CResourceSelectorArgument.Result<T>> {
    private static final Collection<String> EXAMPLES = List.of("minecraft:*", "*:asset", "*");
    public static final Dynamic2CommandExceptionType ERROR_NO_MATCHES = new Dynamic2CommandExceptionType(
        (object, object2) -> Component.translatableEscape("argument.resource_selector.not_found", object, object2)
    );
    final ResourceKey<? extends Registry<T>> registryKey;

    private CResourceSelectorArgument(ResourceKey<? extends Registry<T>> resourceKey) {
        this.registryKey = resourceKey;
    }

    @Override
    public Result<T> parse(StringReader stringReader) throws CommandSyntaxException {
        String pattern = ensureNamespaced(readPattern(stringReader));
        return new Result<>(this.registryKey, pattern);
    }

    public static <T> Collection<Holder.Reference<T>> parse(StringReader stringReader, HolderLookup<T> holderLookup) {
        String string = ensureNamespaced(readPattern(stringReader));
        return holderLookup.listElements().filter(reference -> matches(string, reference.key().identifier())).toList();
    }

    private static String readPattern(StringReader stringReader) {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && isAllowedPatternCharacter(stringReader.peek())) {
            stringReader.skip();
        }

        return stringReader.getString().substring(i, stringReader.getCursor());
    }

    private static boolean isAllowedPatternCharacter(char c) {
        return Identifier.isAllowedInIdentifier(c) || c == '*' || c == '?';
    }

    private static String ensureNamespaced(String string) {
        return !string.contains(":") ? "minecraft:" + string : string;
    }

    private static boolean matches(String string, Identifier resourceLocation) {
        return FilenameUtils.wildcardMatch(resourceLocation.toString(), string);
    }

    public static <T> CResourceSelectorArgument<T> resourceSelector(ResourceKey<? extends Registry<T>> resourceKey) {
        return new CResourceSelectorArgument<>(resourceKey);
    }

    @SuppressWarnings("unchecked")
    public static <T> Result<T> getSelectedResources(CommandContext<FabricClientCommandSource> commandContext, String string) {
        return commandContext.getArgument(string, Result.class);
    }

    public static <T> Collection<Holder.Reference<T>> getSelectedResources(
        CommandContext<FabricClientCommandSource> commandContext, String string, ResourceKey<? extends Registry<T>> resourceKey
    ) throws CommandSyntaxException {
        Result<T> result = getSelectedResources(commandContext, string);
        return result.selectFromRegistry(commandContext.getSource().holderLookups());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        SuggestionContext suggestionContext = ClientArguments.toSuggestionContext(commandContext.getSource());
        return suggestionContext.suggestRegistryElements(commandContext, this.registryKey, SuggestionContext.ElementSuggestionType.ELEMENTS, suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static class Result<T> {
        private final ResourceKey<? extends Registry<? extends T>> registryKey;
        private final String pattern;

        public Result(final ResourceKey<? extends Registry<? extends T>> registryKey, final String pattern) {
            this.registryKey = registryKey;
            this.pattern = pattern;
        }

        public Collection<Holder.Reference<T>> selectFromRegistry(final HolderLookup.Provider registries) throws CommandSyntaxException {
            HolderLookup.RegistryLookup<T> registryLookup = registries.lookupOrThrow(this.registryKey);
            List<Holder.Reference<T>> results = registryLookup.listElements()
                .filter(element -> matches(this.pattern, element.key().identifier()))
                .toList();
            if (results.isEmpty()) {
                throw ERROR_NO_MATCHES.create(this.pattern, this.registryKey.identifier());
            }
            return results;
        }
    }
}
