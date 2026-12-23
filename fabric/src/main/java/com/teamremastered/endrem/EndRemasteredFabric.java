package com.teamremastered.endrem;

import com.teamremastered.endrem.config.ConfigUtil;
import com.teamremastered.endrem.registry.RegisterHandler;
import net.fabricmc.api.ModInitializer;

public class EndRemasteredFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        RegisterHandler.init();
        ConfigUtil.getERConfig();
    }
}