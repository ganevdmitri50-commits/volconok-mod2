package com.volchonok.client;

import com.volchonok.data.Ability;
import com.volchonok.data.ModCapabilities;
import com.volchonok.data.WerewolfData;
import com.volchonok.network.AbilityActionPacket;
import com.volchonok.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Map;

/** Меню оборотня: уровень, опыт и переключатели способностей. */
public class WerewolfScreen extends Screen {
    private final Map<Ability, Button> buttons = new EnumMap<>(Ability.class);

    public WerewolfScreen() {
        super(Component.translatable("screen.volchonok.title"));
    }

    private static WerewolfData data() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? null : mc.player.getCapability(ModCapabilities.WEREWOLF).resolve().orElse(null);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = 72;
        int i = 0;
        for (Ability ability : Ability.values()) {
            Button button = Button.builder(Component.empty(),
                            btn -> ModNetwork.CHANNEL.sendToServer(new AbilityActionPacket(ability.ordinal())))
                    .bounds(cx - 110, top + i * 24, 220, 20)
                    .build();
            this.addRenderableWidget(button);
            this.buttons.put(ability, button);
            i++;
        }
        refresh();
    }

    @Override
    public void tick() {
        refresh();
    }

    private void refresh() {
        WerewolfData d = data();
        long time = this.minecraft != null && this.minecraft.level != null ? this.minecraft.level.getGameTime() : 0L;
        for (Map.Entry<Ability, Button> entry : buttons.entrySet()) {
            Ability a = entry.getKey();
            Button b = entry.getValue();
            Component name = Component.translatable(a.translationKey());
            String key = Keybinds.forAbility(a).getTranslatedKeyMessage().getString();

            if (d == null || !d.isWerewolf()) {
                b.active = false;
                b.setMessage(Component.literal("").append(name));
            } else if (d.getLevel() < a.minLevel) {
                b.active = false;
                b.setMessage(Component.literal("").append(name).append(" - ")
                        .append(Component.translatable("gui.volchonok.locked", a.minLevel)));
            } else if (d.isSuppressed(time)) {
                b.active = false;
                b.setMessage(Component.literal("").append(name).append(" - ")
                        .append(Component.translatable("hud.volchonok.suppressed")));
            } else {
                b.active = true;
                Component state = a == Ability.ROAR
                        ? Component.translatable("gui.volchonok.use")
                        : Component.translatable(d.isOn(a) ? "gui.volchonok.on" : "gui.volchonok.off");
                b.setMessage(Component.literal("").append(name).append(": ").append(state)
                        .append(" [" + key + "]"));
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int cx = this.width / 2;
        g.drawCenteredString(this.font, this.title, cx, 20, 0xFFD24A);

        WerewolfData d = data();
        if (d != null && d.isWerewolf()) {
            Component rank = Component.translatable(
                    d.getLevel() >= WerewolfData.MAX_LEVEL ? "rank.volchonok.alpha" : "rank.volchonok.beta");
            g.drawCenteredString(this.font,
                    Component.translatable("screen.volchonok.level", rank, d.getLevel(), WerewolfData.MAX_LEVEL),
                    cx, 36, 0xFFFFFF);

            int barW = 180;
            int x0 = cx - barW / 2;
            g.fill(x0 - 1, 48, x0 + barW + 1, 58, 0xFF000000);
            g.fill(x0, 49, x0 + barW, 57, 0xFF333333);
            int need = Math.max(1, d.xpForNext());
            int filled = d.getLevel() >= WerewolfData.MAX_LEVEL ? barW : (int) (barW * (d.getXp() / (float) need));
            g.fill(x0, 49, x0 + Math.min(barW, filled), 57, 0xFFE0A030);

            Component xpText = d.getLevel() >= WerewolfData.MAX_LEVEL
                    ? Component.translatable("screen.volchonok.max")
                    : Component.translatable("screen.volchonok.xp", d.getXp(), need);
            g.drawCenteredString(this.font, xpText, cx, 60, 0xCCCCCC);
        } else {
            g.drawCenteredString(this.font, Component.translatable("screen.volchonok.not_werewolf"), cx, 40, 0xAAAAAA);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Keybinds.MENU.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
