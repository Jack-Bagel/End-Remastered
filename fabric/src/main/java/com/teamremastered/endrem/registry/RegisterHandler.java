package com.teamremastered.endrem.registry;

import com.teamremastered.endrem.EndRemasteredCommon;
import com.teamremastered.endrem.command.ERCommands;
import com.teamremastered.endrem.item.EyeData;
import com.teamremastered.endrem.util.LootInjection;
import com.teamremastered.endrem.util.TabLoader;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Collection;

public class RegisterHandler {



    public static void init() {
        /* Blocks & Items */
        register(BuiltInRegistries.BLOCK, CommonBlockRegistry.registerERBlocks());
        register(BuiltInRegistries.DATA_COMPONENT_TYPE, CommonDataComponentRegistry.registerDataComponent());
        register(BuiltInRegistries.ITEM, CommonItemRegistry.registerERItems());
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, EndRemasteredCommon.ModResourceLocation("end_portal_frame_block_entity"), CommonBlockRegistry.END_PORTAL_FRAME_BLOCK_ENTITY);
        DynamicRegistries.registerSynced(CommonRegistryKey.EYE_DATA, EyeData.CODEC);

        /* Miscellaneous */
        ERTrades.registerVillagerTrades();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, EndRemasteredCommon.ModResourceLocation("endrem_tab"), TabLoader.EYES_TAB);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ERCommands.register(dispatcher));

        ServerLifecycleEvents.SERVER_STARTED.register(LootInjection::warnInvalidEyeInjections);

        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            LootInjection.addPools(key.location(), registries, table::withPool);
        });
    }

    private static <T> void register(Registry<T> registry, Collection<ERRegistryObject<T>> objects) {
        for (ERRegistryObject<T> object : objects) {
            Registry.register(registry, EndRemasteredCommon.ModResourceLocation(object.id()), object.object());
        }
    }
}