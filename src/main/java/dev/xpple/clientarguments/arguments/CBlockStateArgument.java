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
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public class CBlockStateArgument implements ArgumentType<CBlockInput> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stone", "minecraft:stone", "stone[foo=bar]", "foo{bar=baz}");

    private CBlockStateArgument() {
    }

    public static CBlockStateArgument blockState() {
        return new CBlockStateArgument();
    }

    @Override
    public CBlockInput parse(final StringReader stringReader) throws CommandSyntaxException {
        return this.parse(stringReader, CommandBox.grabParseContext());
    }

    @Override
    public <S> CBlockInput parse(final StringReader stringReader, final S source) throws CommandSyntaxException {
        ParseContext context = ClientArguments.toParseContext(source);
        HolderGetter<Block> blocks = context.holderGetters().lookupOrThrow(Registries.BLOCK);
        BlockStateParser.BlockResult blockResult = BlockStateParser.parseForBlock(blocks, stringReader, true);
        return new CBlockInput(blockResult.blockState(), blockResult.properties().keySet(), blockResult.nbt());
    }

    public static CBlockInput getBlockState(final CommandContext<FabricClientCommandSource> context, final String name) {
        return context.getArgument(name, CBlockInput.class);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        try {
            return BlockStateParser.fillSuggestions(ClientArguments.toSuggestionContext(context), builder, false, true);
        } catch (CommandSyntaxException e) {
            return Suggestions.empty();
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}
