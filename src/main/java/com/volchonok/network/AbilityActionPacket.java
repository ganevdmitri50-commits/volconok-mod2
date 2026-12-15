package com.volchonok.network;

import com.volchonok.data.Ability;
import com.volchonok.logic.WerewolfLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент -> сервер: игрок нажал кнопку способности. */
public class AbilityActionPacket {
    private final int abilityId;

    public AbilityActionPacket(int abilityId) {
        this.abilityId = abilityId;
    }

    public static AbilityActionPacket decode(FriendlyByteBuf buf) {
        return new AbilityActionPacket(buf.readVarInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(abilityId);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            Ability ability = Ability.byId(abilityId);
            if (player != null && ability != null) {
                WerewolfLogic.handleAction(player, ability);
            }
        });
        c.setPacketHandled(true);
    }
}
