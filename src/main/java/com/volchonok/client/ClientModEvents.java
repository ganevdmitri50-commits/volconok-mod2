package com.volchonok.client;

import com.volchonok.VolchonokMod;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Клиентские события (шина мода): клавиши, HUD, слои отрисовки. */
@Mod.EventBusSubscriber(modid = VolchonokMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() { }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(Keybinds.TRANSFORM);
        event.register(Keybinds.CLAWS);
        event.register(Keybinds.VISION);
        event.register(Keybinds.STRENGTH);
        event.register(Keybinds.REGEN);
        event.register(Keybinds.ROAR);
        event.register(Keybinds.MENU);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("werewolf_hud", WerewolfHud.OVERLAY);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WerewolfLayer.LAYER, WerewolfLayer::createLayer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new WerewolfLayer(renderer, event.getEntityModels()));
            }
        }
    }
}
