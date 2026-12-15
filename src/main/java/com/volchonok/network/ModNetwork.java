package com.volchonok.network;

import com.volchonok.VolchonokMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(VolchonokMod.MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private ModNetwork() { }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, AbilityActionPacket.class,
                AbilityActionPacket::encode, AbilityActionPacket::decode, AbilityActionPacket::handle);
        CHANNEL.registerMessage(id++, SyncDataPacket.class,
                SyncDataPacket::encode, SyncDataPacket::decode, SyncDataPacket::handle);
    }
}
