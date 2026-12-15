package com.volchonok.client;

import com.volchonok.data.Ability;
import com.volchonok.data.ModCapabilities;
import com.volchonok.data.WerewolfData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Небольшая панель в левом верхнем углу: уровень, опыт и состояние способностей. */
public final class WerewolfHud {
    public static final IGuiOverlay OVERLAY = WerewolfHud::render;

    private WerewolfHud() { }

    private static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        WerewolfData d = mc.player.getCapability(ModCapabilities.WEREWOLF).resolve().orElse(null);
        if (d == null || !d.isWerewolf()) {
            return;
        }
        boolean suppressed = mc.level != null && d.isSuppressed(mc.level.getGameTime());

        int x = 8;
        int y = 8;
        Component rank = Component.translatable(
                d.getLevel() >= WerewolfData.MAX_LEVEL ? "rank.volchonok.alpha" : "rank.volchonok.beta");
        g.drawString(mc.font, Component.translatable("hud.volchonok.title", rank, d.getLevel()),
                x, y, d.getLevel() >= WerewolfData.MAX_LEVEL ? 0xFF5555 : 0xFFD24A, true);

        // Полоса опыта.
        int barW = 84;
        g.fill(x, y + 11, x + barW, y + 15, 0xAA000000);
        int need = Math.max(1, d.xpForNext());
        int filled = d.getLevel() >= WerewolfData.MAX_LEVEL ? barW : (int) (barW * (d.getXp() / (float) need));
        g.fill(x, y + 11, x + Math.min(barW, filled), y + 15, 0xFFE0A030);

        // Иконки способностей.
        Ability[] all = Ability.values();
        for (int i = 0; i < all.length; i++) {
            Ability a = all[i];
            int bx = x + i * 14;
            int by = y + 19;
            boolean unlocked = d.isUnlocked(a);
            boolean on = d.isOn(a) && !suppressed;
            int bg = !unlocked ? 0x88222222 : (on ? 0xCCD9A520 : 0xAA444444);
            g.fill(bx, by, bx + 12, by + 12, bg);
            String key = Keybinds.forAbility(a).getTranslatedKeyMessage().getString();
            if (key.length() > 1) {
                key = key.substring(0, 1);
            }
            g.drawString(mc.font, key, bx + 4, by + 2, unlocked ? 0xFFFFFF : 0x777777, false);
        }

        if (suppressed) {
            g.drawString(mc.font, Component.translatable("hud.volchonok.suppressed"), x, y + 34, 0xFF5555, true);
        }
    }
}
