package com.teamremastered.endrem;

import com.teamremastered.endrem.config.ConfigOptions;
import com.teamremastered.endrem.registry.RegisterHandler;
import net.fabricmc.api.ModInitializer;

public class EndRemasteredFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        RegisterHandler.init();
        ConfigOptions.getERConfig();
    }
}