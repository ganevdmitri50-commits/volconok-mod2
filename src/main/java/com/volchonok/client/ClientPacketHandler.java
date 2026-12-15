package com.volchonok.client;

import com.volchonok.data.ModCapabilities;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Обработка пакетов на клиенте (вызывается только через DistExecutor). */
public final class ClientPacketHandler {
    private ClientPacketHandler() { }

    public static void handle(int entityId, CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof Player player) {
            player.getCapability(ModCapabilities.WEREWOLF).ifPresent(data -> data.load(tag));
        }
    }
}
