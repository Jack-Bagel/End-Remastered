package com.teamremastered.endrem.registry;

import com.teamremastered.endrem.EndRemasteredCommon;
import com.teamremastered.endrem.item.EyeData;
import com.teamremastered.endrem.util.LootInjection;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.*;
import net.neoforged.bus.api.IEventBus;

public class RegisterHandler {
    public static void init(IEventBus modEventBus) {
        ERTrades.init(modEventBus);
        ERCommands.init(modEventBus);
        ERTabs.init(modEventBus);

        modEventBus.addListener(RegisterHandler::registerEndRemastered);
        modEventBus.addListener(RegisterHandler::registerEndRemasteredDataPack);

        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            LootInjection.warnInvalidEyeInjections(event.getServer());
        });

        NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) -> {
            LootInjection.addPools(event.getName(), event.getRegistries(), pool -> event.getTable().addPool(pool.build()));
        });

    }

    private static void registerEndRemastered(RegisterEvent event) {

        event.register(Registries.BLOCK, registry -> {
            for (ERRegistryObject<Block> registryObject : CommonBlockRegistry.registerERBlocks()) {
                registry.register(EndRemasteredCommon.ModResourceLocation(registryObject.id()), registryObject.object());
            }
        });

        event.register(Registries.ITEM, registry -> {

            /* Register */
            for (ERRegistryObject<Item> registryObject : CommonItemRegistry.registerERItems()) {
                registry.register(EndRemasteredCommon.ModResourceLocation(registryObject.id()), registryObject.object());
            }
        });


        event.register(Registries.DATA_COMPONENT_TYPE, registry -> {
            for (ERRegistryObject<DataComponentType<?>> registryObject : CommonDataComponentRegistry.registerDataComponent()) {
                registry.register(EndRemasteredCommon.ModResourceLocation(registryObject.id()), registryObject.object());
            }
        });

        event.register(Registries.BLOCK_ENTITY_TYPE, registry -> registry.register(EndRemasteredCommon.ModResourceLocation("end_portal_frame_block_entity"),CommonBlockRegistry.END_PORTAL_FRAME_BLOCK_ENTITY));
    }

    private static void registerEndRemasteredDataPack(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(CommonRegistryKey.EYE_DATA, EyeData.CODEC, EyeData.CODEC);
    }

}