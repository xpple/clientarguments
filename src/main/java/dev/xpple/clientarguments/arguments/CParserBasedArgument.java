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
import net.minecraft.util.parsing.packrat.commands.CommandArgumentParser;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;

import java.util.concurrent.CompletableFuture;

public abstract class CParserBasedArgument<S extends CommandParserState, T> implements ArgumentType<T> {
    private final CommandParserState.Factory<? extends S> factory;
    private final CommandArgumentParser<S, T> parser;

    protected CParserBasedArgument(final CommandParserState.Factory<? extends S> factory, final CommandArgumentParser<S, T> parser) {
        this.factory = factory;
        this.parser = parser;
    }

    @Override
    public T parse(final StringReader reader) throws CommandSyntaxException {
        return this.parse(reader, CommandBox.grabParseContext());
    }

    @Override
    public <U> T parse(final StringReader reader, final U source) throws CommandSyntaxException {
        ParseContext context = ClientArguments.toParseContext(source);
        return this.parser.parseForCommands(this.factory.create(context, reader));
    }

    @Override
    public <U> CompletableFuture<Suggestions> listSuggestions(final CommandContext<U> context, final SuggestionsBuilder builder) {
        try {
            return this.parser.parseForSuggestions(ClientArguments.toSuggestionContext(context), this.factory, builder);
        } catch (CommandSyntaxException e) {
            return Suggestions.empty();
        }
    }
}
