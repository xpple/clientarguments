package dev.xpple.clientarguments;

import com.mojang.brigadier.AmbiguityConsumer;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.xpple.clientarguments.arguments.CEntitySelectorOptions;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.regex.Pattern;

import static dev.xpple.clientarguments.arguments.CAngleArgument.*;
import static dev.xpple.clientarguments.arguments.CBlockPosArgument.*;
import static dev.xpple.clientarguments.arguments.CBlockPredicateArgument.*;
import static dev.xpple.clientarguments.arguments.CBlockStateArgument.*;
import static dev.xpple.clientarguments.arguments.CColumnPosArgument.*;
import static dev.xpple.clientarguments.arguments.CComponentArgument.*;
import static dev.xpple.clientarguments.arguments.CCompoundTagArgument.*;
import static dev.xpple.clientarguments.arguments.CDimensionArgument.*;
import static dev.xpple.clientarguments.arguments.CEntityAnchorArgument.*;
import static dev.xpple.clientarguments.arguments.CEntityArgument.*;
import static dev.xpple.clientarguments.arguments.CGameProfileArgument.*;
import static dev.xpple.clientarguments.arguments.CHexColorArgument.*;
import static dev.xpple.clientarguments.arguments.CIdentifierArgument.*;
import static dev.xpple.clientarguments.arguments.CItemArgument.*;
import static dev.xpple.clientarguments.arguments.CItemPredicateArgument.*;
import static dev.xpple.clientarguments.arguments.CMessageArgument.*;
import static dev.xpple.clientarguments.arguments.CNbtPathArgument.*;
import static dev.xpple.clientarguments.arguments.CNbtTagArgument.*;
import static dev.xpple.clientarguments.arguments.CObjectiveArgument.*;
import static dev.xpple.clientarguments.arguments.CObjectiveCriteriaArgument.*;
import static dev.xpple.clientarguments.arguments.COperationArgument.*;
import static dev.xpple.clientarguments.arguments.CParticleArgument.*;
import static dev.xpple.clientarguments.arguments.CPatternStringArgument.*;
import static dev.xpple.clientarguments.arguments.CRangeArgument.*;
import static dev.xpple.clientarguments.arguments.CResourceArgument.*;
import static dev.xpple.clientarguments.arguments.CResourceOrIdArgument.*;
import static dev.xpple.clientarguments.arguments.CResourceOrTagArgument.*;
import static dev.xpple.clientarguments.arguments.CResourceSelectorArgument.*;
import static dev.xpple.clientarguments.arguments.CRotationArgument.*;
import static dev.xpple.clientarguments.arguments.CScoreHolderArgument.*;
import static dev.xpple.clientarguments.arguments.CScoreboardSlotArgument.*;
import static dev.xpple.clientarguments.arguments.CSlotArgument.*;
import static dev.xpple.clientarguments.arguments.CSlotSourceArgument.*;
import static dev.xpple.clientarguments.arguments.CSlotsArgument.*;
import static dev.xpple.clientarguments.arguments.CStringRepresentableArgument.*;
import static dev.xpple.clientarguments.arguments.CStyleArgument.*;
import static dev.xpple.clientarguments.arguments.CSwingAnimationArgument.*;
import static dev.xpple.clientarguments.arguments.CSwizzleArgument.*;
import static dev.xpple.clientarguments.arguments.CTeamArgument.*;
import static dev.xpple.clientarguments.arguments.CTeamColorArgument.*;
import static dev.xpple.clientarguments.arguments.CTimeArgument.*;
import static dev.xpple.clientarguments.arguments.CUuidArgument.*;
import static dev.xpple.clientarguments.arguments.CVec2Argument.*;
import static dev.xpple.clientarguments.arguments.CVec3Argument.*;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class ClientArguments implements ClientModInitializer {

    public static ParseContext toParseContext(final Object source) {
        if (source instanceof ParseContext context) {
            return context;
        }
        throw new UnsupportedOperationException("Invalid context: " + source);
    }

    public static SuggestionContext toSuggestionContext(final Object source) {
        if (source instanceof SuggestionContext context) {
            return context;
        }
        throw new UnsupportedOperationException("Invalid context: " + source);
    }

    @SuppressWarnings("unchecked")
    public static CommandContext<? extends SuggestionContext> toSuggestionContext(final CommandContext<?> context) {
        toSuggestionContext(context.getSource());
        return (CommandContext<? extends SuggestionContext>) context;
    }

    @Override
    public void onInitializeClient() {
        CEntitySelectorOptions.register();

        if (FabricLoader.getInstance().isDevelopmentEnvironment()) {
            ClientCommandRegistrationCallback.EVENT.register(ClientArguments::registerTestCommand);
        }
    }

    /**
     * <p>
     * Registering this test command will trigger {@link com.mojang.brigadier.tree.CommandNode#findAmbiguities(AmbiguityConsumer)},
     * which checks the validity of the example inputs - and with that also the validity of the argument in question.
     */
    private static void registerTestCommand(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
        dispatcher.register(literal("clientarguments:test")
            .then(literal("angle").then(argument("angle", angle())
                .executes(ctx -> consume(getAngle(ctx, "angle")))))
            .then(literal("blockpos").then(argument("blockpos", blockPos())
                .executes(ctx -> consume(getBlockPos(ctx, "blockpos")))))
            .then(literal("blockpredicate").then(argument("blockpredicate", blockPredicate())
                .executes(ctx -> consume(getBlockPredicate(ctx, "blockpredicate")))))
            .then(literal("blockstate").then(argument("blockstate", blockState())
                .executes(ctx -> consume(getBlockState(ctx, "blockstate")))))
            .then(literal("columnpos").then(argument("columnpos", columnPos())
                .executes(ctx -> consume(getColumnPos(ctx, "columnpos")))))
            .then(literal("dimension").then(argument("dimension", dimension())
                .executes(ctx -> consume(getDimension(ctx, "dimension")))))
            .then(literal("entityanchor").then(argument("entityanchor", entityAnchor())
                .executes(ctx -> consume(getEntityAnchor(ctx, "entityanchor")))))
            .then(literal("entity").then(argument("entity", entity())
                .executes(ctx -> consume(getEntity(ctx, "entity")))))
            .then(literal("enum").then(argument("enum", enumArg(GameType.class))
                .executes(ctx -> consume(getStringRepresentable(ctx, "enum")))))
            .then(literal("gameprofile").then(argument("gameprofile", gameProfile())
                .executes(ctx -> consume(getProfileArgument(ctx, "gameprofile")))))
            .then(literal("hexcolor").then(argument("hexcolor", hexColor())
                .executes(ctx -> consume(getHexColor(ctx, "hexcolor")))))
            .then(literal("identifier").then(argument("identifier", id())
                .executes(ctx -> consume(getId(ctx, "identifier")))))
            .then(literal("itempredicate").then(argument("itempredicate", itemPredicate())
                .executes(ctx -> consume(getItemStackPredicate(ctx, "itempredicate")))))
            .then(literal("itemslot").then(argument("itemslot", itemSlot())
                .executes(ctx -> consume(getItemSlot(ctx, "itemslot")))))
            .then(literal("itemstack").then(argument("itemstack", itemStack())
                .executes(ctx -> consume(getItemStackArgument(ctx, "itemstack")))))
            .then(literal("message").then(argument("message", message())
                .executes(ctx -> consume(getMessage(ctx, "message")))))
            .then(literal("compoundtag").then(argument("compoundtag", compoundTag())
                .executes(ctx -> consume(getCompoundTag(ctx, "compoundtag")))))
            .then(literal("nbttag").then(argument("nbttag", nbtTag())
                .executes(ctx -> consume(getNbtTag(ctx, "nbttag")))))
            .then(literal("nbtpath").then(argument("nbtpath", nbtPath())
                .executes(ctx -> consume(getNbtPath(ctx, "nbtpath")))))
            .then(literal("intrange").then(argument("intrange", intRange())
                .executes(ctx -> consume(Ints.getRangeArgument(ctx, "intrange")))))
            .then(literal("floatrange").then(argument("floatrange", floatRange())
                .executes(ctx -> consume(Floats.getRangeArgument(ctx, "floatrange")))))
            .then(literal("operation").then(argument("operation", operation())
                .executes(ctx -> consume(getOperation(ctx, "operation")))))
            .then(literal("patternstring").then(argument("patternstring", patternString(Pattern.compile("[a-z]+")))
                .executes(ctx -> consume(getPatternString(ctx, "patternstring")))))
            .then(literal("particleeffect").then(argument("particleeffect", particle())
                .executes(ctx -> consume(getParticle(ctx, "particleeffect")))))
            .then(literal("resourceholder").then(argument("resourceholder", lootTable(LootContextParamSets.CHEST))
                .executes(ctx -> consume(getLootTable(ctx, "resourceholder")))))
            .then(literal("dialog").then(argument("dialog", dialog())
                .executes(ctx -> consume(getDialog(ctx, "dialog")))))
            .then(literal("feature").then(argument("feature", feature())
                .executes(ctx -> consume(getFeature(ctx, "feature")))))
            .then(literal("resourceholderpredicate").then(argument("resourceholderpredicate", resourceOrTag(Registries.BIOME))
                .executes(ctx -> consume(getResourceOrTag(ctx, "resourceholderpredicate", Registries.BIOME)))))
            .then(literal("resourceholderreference").then(argument("resourceholderreference", resource(Registries.ENCHANTMENT))
                .executes(ctx -> consume(getEnchantment(ctx, "resourceholderreference")))))
            .then(literal("resourcestructure").then(argument("resourcestructure", resource(Registries.STRUCTURE))
                .executes(ctx -> consume(getStructure(ctx, "resourcestructure")))))
            .then(literal("resourceselector").then(argument("resourceselector", resourceSelector(Registries.ITEM))
                .executes(ctx -> consume(getSelectedResources(ctx, "resourceselector", Registries.ITEM)))))
            .then(literal("rotation").then(argument("rotation", rotation())
                .executes(ctx -> consume(getRotation(ctx, "rotation")))))
            .then(literal("scoreboardcriterion").then(argument("scoreboardcriterion", criteria())
                .executes(ctx -> consume(getCriteria(ctx, "scoreboardcriterion")))))
            .then(literal("scoreboardobjective").then(argument("scoreboardobjective", objective())
                .executes(ctx -> consume(getObjective(ctx, "scoreboardobjective")))))
            .then(literal("scoreboardslot").then(argument("scoreboardslot", scoreboardSlot())
                .executes(ctx -> consume(getScoreboardSlot(ctx, "scoreboardslot")))))
            .then(literal("scoreholder").then(argument("scoreholder", scoreHolder())
                .executes(ctx -> consume(getScoreHolder(ctx, "scoreholder")))))
            .then(literal("slotrange").then(argument("slotrange", slots())
                .executes(ctx -> consume(getSlots(ctx, "slotrange")))))
            .then(literal("slotsource").then(argument("slotsource", slotSource(LootContextParamSets.COMMAND_SLOT_SOURCE))
                .executes(ctx -> consume(getSlotSource(ctx, "slotsource")))))
            .then(literal("style").then(argument("style", style())
                .executes(ctx -> consume(getStyle(ctx, "style")))))
            .then(literal("swinganimation").then(argument("swinganimation", swingAnimationType())
                .executes(ctx -> consume(getSwingAnimationType(ctx, "swinganimation")))))
            .then(literal("swizzle").then(argument("swizzle", swizzle())
                .executes(ctx -> consume(getSwizzle(ctx, "swizzle")))))
            .then(literal("team").then(argument("team", team())
                .executes(ctx -> consume(getTeam(ctx, "team")))))
            .then(literal("teamcolor").then(argument("teamcolor", teamColor())
                .executes(ctx -> consume(getTeamColor(ctx, "teamcolor")))))
            .then(literal("component").then(argument("component", component())
                .executes(ctx -> consume(getComponent(ctx, "component")))))
            .then(literal("time").then(argument("time", time())
                .executes(ctx -> consume(getTime(ctx, "time")))))
            .then(literal("uuid").then(argument("uuid", uuid())
                .executes(ctx -> consume(getUuid(ctx, "uuid")))))
            .then(literal("vec2").then(argument("vec2", vec2())
                .executes(ctx -> consume(getVec2(ctx, "vec2")))))
            .then(literal("vec3").then(argument("vec3", vec3())
                .executes(ctx -> consume(getVec3(ctx, "vec3")))))
        );
    }

    private static int consume(Object object) {
        return Command.SINGLE_SUCCESS;
    }
}
