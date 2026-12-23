package com.teamremastered.endrem.registry;

import com.teamremastered.endrem.EndRemasteredCommon;
import com.teamremastered.endrem.command.ERCommands;
import com.teamremastered.endrem.item.EyeData;
import com.teamremastered.endrem.util.EyeTrades;
import com.teamremastered.endrem.util.LootInjection;
import com.teamremastered.endrem.util.TabLoader;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.VillagerProfession;

import java.util.Collection;

public class RegisterHandler {

    public static void init() {
        // Blocks & Items
        register(BuiltInRegistries.BLOCK, CommonBlockRegistry.registerERBlocks());
        register(BuiltInRegistries.DATA_COMPONENT_TYPE, CommonDataComponentRegistry.registerDataComponent());
        register(BuiltInRegistries.ITEM, CommonItemRegistry.registerERItems());
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, EndRemasteredCommon.ModResourceLocation("end_portal_frame_block_entity"), CommonBlockRegistry.END_PORTAL_FRAME_BLOCK_ENTITY);
        DynamicRegistries.registerSynced(CommonRegistryKey.EYE_DATA, EyeData.CODEC);

        // Creative tab
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, EndRemasteredCommon.ModResourceLocation("endrem_tab"), TabLoader.EYES_TAB);

        // Commands
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ERCommands.register(dispatcher));

        // Loot injection warnings
        ServerLifecycleEvents.SERVER_STARTED.register(LootInjection::warnInvalidEyeInjections);

        // Loot table injection
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            LootInjection.addPools(key.location(), registries, table::withPool);
        });

        // Villager trade
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.CLERIC, 5, (factories, rebalanced) -> {
            if (!rebalanced) {
                factories.add(EyeTrades::evilEyeOffer);
            }
        });

        // Wanderer trade
        TradeOfferHelper.registerWanderingTraderOffers(2, factories -> {
            factories.add(EyeTrades::evilEyeOffer);
        });
    }

    private static <T> void register(Registry<T> registry, Collection<ERRegistryObject<T>> objects) {
        for (ERRegistryObject<T> object : objects) {
            Registry.register(registry, EndRemasteredCommon.ModResourceLocation(object.id()), object.object());
        }
    }
}