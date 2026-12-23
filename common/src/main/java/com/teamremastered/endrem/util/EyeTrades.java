package com.teamremastered.endrem.util;

import com.teamremastered.endrem.EndRemasteredCommon;
import com.teamremastered.endrem.component.EyeDataComponent;
import com.teamremastered.endrem.registry.CommonDataComponentRegistry;
import com.teamremastered.endrem.registry.CommonItemRegistry;
import com.teamremastered.endrem.registry.CommonRegistryKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.Optional;

public class EyeTrades {
    private static final ResourceLocation EVIL_EYE = EndRemasteredCommon.ModResourceLocation("evil_eye");

    public static MerchantOffer evilEyeOffer(Entity trader, RandomSource random) {
        if (!EyeDataManager.isEyeLoaded(EVIL_EYE, trader.registryAccess().lookup(CommonRegistryKey.EYE_DATA))) {
            return null;
        }

        ItemStack eye = new ItemStack(CommonItemRegistry.DUMMY_EYE);
        eye.set(CommonDataComponentRegistry.DATA_EYE_COMPONENT, new EyeDataComponent(EVIL_EYE));

        final int max = 16;
        final int min = 12;
        final int price = random.nextInt(min, max);

        ItemCost emeralds = new ItemCost(Items.EMERALD, price);
        ItemCost rabbitFoot = new ItemCost(Items.RABBIT_FOOT);

        return new MerchantOffer(emeralds, Optional.of(rabbitFoot), eye, 1, 30, 0.2F);
    }
}
