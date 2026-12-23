package com.teamremastered.endrem.registry;

import com.teamremastered.endrem.util.EyeTrades;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

public class ERTrades {

    public static void init(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(ERTrades::onVillagerTradesEvent);
        NeoForge.EVENT_BUS.addListener(ERTrades::onWandererTradesEvent);
    }

    private static void onVillagerTradesEvent(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CLERIC) {
            event.getTrades().get(5).add(EyeTrades::evilEyeOffer);
        }
    }

    private static void onWandererTradesEvent(WandererTradesEvent event) {
        event.getRareTrades().add(EyeTrades::evilEyeOffer);
    }
}