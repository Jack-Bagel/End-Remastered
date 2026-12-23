package com.teamremastered.endrem;

import net.minecraft.resources.ResourceLocation;

public class EndRemasteredCommon {

    public static ResourceLocation ModResourceLocation(String id) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, id);
    }
}