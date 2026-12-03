package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.xpple.clientarguments.ClientArguments;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class CItemArgument implements ArgumentType<ItemInput> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stick", "minecraft:stick", "stick{foo=bar}");

    private CItemArgument() {
    }

    public static CItemArgument itemStack() {
        return new CItemArgument();
    }

    public static <S> ItemInput getItemStackArgument(final CommandContext<S> context, final String name) {
        return context.getArgument(name, ItemInput.class);
    }

    @Override
    public ItemInput parse(final StringReader stringReader) throws CommandSyntaxException {
        return this.parse(stringReader, CommandBox.grabParseContext());
    }

    @Override
    public <S> ItemInput parse(final StringReader stringReader, final S source) throws CommandSyntaxException {
        ParseContext context = ClientArguments.toParseContext(source);
        return new ItemParser(context.holderGetters()).parse(stringReader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        SuggestionContext suggestionContext = ClientArguments.toSuggestionContext(context.getSource());
        try {
            return new ItemParser(suggestionContext.holderGetters()).fillSuggestions(ClientArguments.toSuggestionContext(context), builder);
        } catch (CommandSyntaxException e) {
            return Suggestions.empty();
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
