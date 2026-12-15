package com.volchonok.data;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class ModCapabilities {
    public static final Capability<WerewolfData> WEREWOLF = CapabilityManager.get(new CapabilityToken<>() { });

    private ModCapabilities() { }

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(WerewolfData.class);
    }
}
