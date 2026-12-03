package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CPatternStringArgument implements ArgumentType<String> {
    public static final SimpleCommandExceptionType NOT_MATCHED_EXCEPTION = new SimpleCommandExceptionType(Component.translatable("argument.pattern.not_matched"));
    private final Pattern pattern;
    private final Optional<Component> errorMessage;

    private CPatternStringArgument(Pattern pattern, Optional<Component> errorMessage) {
        this.pattern = pattern;
        this.errorMessage = errorMessage;
    }

    public static CPatternStringArgument patternString(Pattern pattern) {
        return new CPatternStringArgument(pattern, Optional.empty());
    }

    public static CPatternStringArgument patternString(Pattern pattern, Component errorMessage) {
        return new CPatternStringArgument(pattern, Optional.of(errorMessage));
    }

    public static String getPatternString(final CommandContext<FabricClientCommandSource> context, final String name) {
        return context.getArgument(name, String.class);
    }

    @Override
    public String parse(final StringReader reader) throws CommandSyntaxException {
        String fullString = reader.getString();
        Matcher matcher = this.pattern.matcher(fullString).region(reader.getCursor(), fullString.length());
        if (!matcher.lookingAt()) {
            CommandSyntaxException exception = NOT_MATCHED_EXCEPTION.createWithContext(reader);
            if (this.errorMessage.isPresent()) {
                exception = new CommandSyntaxException(exception.getType(), this.errorMessage.get(), exception.getInput(), exception.getCursor());
            }
            throw exception;
        }
        reader.setCursor(matcher.end());
        return matcher.group(0);
    }

    public Pattern pattern() {
        return this.pattern;
    }

    public Optional<Component> errorMessage() {
        return this.errorMessage;
    }
}
