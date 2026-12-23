package com.teamremastered.endrem.registry;

import com.teamremastered.endrem.util.EyeTrades;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;

public class ERTrades {

    public static void registerVillagerTrades() {
            TradeOfferHelper.registerVillagerOffers(VillagerProfession.CLERIC, 5, (factories, rebalanced) -> {
                if (!rebalanced) {
                    factories.add(EyeTrades::evilEyeOffer);
                }
            });

            TradeOfferHelper.registerWanderingTraderOffers(2, factories -> {
                factories.add(EyeTrades::evilEyeOffer);
            });
    }
}