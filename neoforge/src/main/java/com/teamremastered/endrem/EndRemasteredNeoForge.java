package com.teamremastered.endrem;


import com.teamremastered.endrem.config.ConfigOptions;
import com.teamremastered.endrem.registry.RegisterHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class EndRemasteredNeoForge {
    public EndRemasteredNeoForge(IEventBus modEventBus) {
        RegisterHandler.init(modEventBus);
        ConfigOptions.getERConfig();
    }
}