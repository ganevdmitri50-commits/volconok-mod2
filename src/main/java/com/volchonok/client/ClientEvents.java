package com.volchonok.client;

import com.volchonok.VolchonokMod;
import com.volchonok.data.Ability;
import com.volchonok.network.AbilityActionPacket;
import com.volchonok.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Клиентские события (шина Forge): обработка нажатий клавиш. */
@Mod.EventBusSubscriber(modid = VolchonokMod.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() { }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        for (Ability ability : Ability.values()) {
            while (Keybinds.forAbility(ability).consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(ability.ordinal()));
            }
        }

        while (Keybinds.MENU.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new WerewolfScreen());
            }
        }
    }
}
