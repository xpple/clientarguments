package dev.xpple.clientarguments.arguments;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

public class CSuggestionProviders {
    public static final SuggestionProvider<FabricClientCommandSource> AVAILABLE_SOUNDS = (context, builder) -> SuggestionContext.suggestResource(context.getSource().availableSounds(), builder);
    public static final SuggestionProvider<FabricClientCommandSource> SUMMONABLE_ENTITIES = (context, builder) -> SuggestionContext.suggestResource(BuiltInRegistries.ENTITY_TYPE.stream().filter(EntityType::canSummon), builder, EntityType::getKey, EntityType::getDescription);
}
