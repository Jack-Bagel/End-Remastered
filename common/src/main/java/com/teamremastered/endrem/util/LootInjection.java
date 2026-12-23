package com.teamremastered.endrem.util;

import com.teamremastered.endrem.Constants;
import com.teamremastered.endrem.EndRemasteredCommon;
import com.teamremastered.endrem.registry.CommonRegistryKey;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

import java.util.Collection;
import java.util.Map;
import java.util.function.Consumer;

public class LootInjection {

    private static final Map<ResourceLocation, ResourceLocation> INGREDIENT_TABLES = Map.of(
            ResourceLocation.withDefaultNamespace("entities/witch"),
            EndRemasteredCommon.ModResourceLocation("minecraft/entities/witch"),
            ResourceLocation.withDefaultNamespace("entities/skeleton_horse"),
            EndRemasteredCommon.ModResourceLocation("minecraft/entities/skeleton_horse"));

    public static void addPools(ResourceLocation table, HolderLookup.Provider registries, Consumer<LootPool.Builder> pools) {
        EyeDataManager.getDynamicEyes(registries.lookup(CommonRegistryKey.EYE_DATA)).forEach( eye -> {
            eye.injections().forEach(injection ->  {
                if (injection.targetTableIDs().contains(table)) {
                    pools.accept(reference(injection.sourceTableID()));
                }
            });
        });

        ResourceLocation ingredients = INGREDIENT_TABLES.get(table);
        if (ingredients != null) {
            pools.accept(reference(ingredients));
        }
    }

    private static LootPool.Builder reference(ResourceLocation source) {
        return LootPool.lootPool().add(NestedLootTable.lootTableReference(
                ResourceKey.create(Registries.LOOT_TABLE, source)));
    }

    public static void warnInvalidEyeInjections(MinecraftServer server) {
        Collection<ResourceLocation> tables = server.reloadableRegistries().getKeys(Registries.LOOT_TABLE);

        EyeDataManager.getDynamicEyes(server.registryAccess().lookup(CommonRegistryKey.EYE_DATA)).forEach( eye -> {
            eye.injections().forEach(injection -> {
                if (injection.sourceTableID().equals(ResourceLocation.withDefaultNamespace("empty")))
                    Constants.LOGGER.warn("\"{}\" has an injection without a source_table_id.", eye.id());

                injection.targetTableIDs().forEach(target -> {
                    if (!tables.contains(target))
                        Constants.LOGGER.warn("\"{}\" targets an unknown loot table: {}", eye.id(), target);
                });
            });
        });
    }
}
