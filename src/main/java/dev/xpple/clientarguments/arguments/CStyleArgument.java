package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.parsing.packrat.commands.CommandArgumentParser;

import java.util.Collection;
import java.util.List;

public class CStyleArgument extends CParserBasedArgument<CommandArgumentParser.RegistryAwareState, Style> {
    private static final Collection<String> EXAMPLES = List.of("{\"bold\": true}\n");
    public static final DynamicCommandExceptionType INVALID_STYLE_EXCEPTION = new DynamicCommandExceptionType(style -> Component.translatableEscape("argument.style.invalid", style));

    private CStyleArgument() {
        super(CommandArgumentParser.RegistryAwareState.FACTORY, CommandArgumentParser.withCodec(NbtOps.INSTANCE, SnbtGrammar.createParser(NbtOps.INSTANCE), Style.Serializer.CODEC, INVALID_STYLE_EXCEPTION));
    }

    public static CStyleArgument style() {
        return new CStyleArgument();
    }

    public static Style getStyle(final CommandContext<FabricClientCommandSource> context, final String name) {
        return context.getArgument(name, Style.class);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
