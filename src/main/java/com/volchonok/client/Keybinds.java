package com.volchonok.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.volchonok.data.Ability;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class Keybinds {
    public static final String CATEGORY = "key.categories.volchonok";

    public static final KeyMapping TRANSFORM = new KeyMapping("key.volchonok.transform",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);
    public static final KeyMapping CLAWS = new KeyMapping("key.volchonok.claws",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY);
    public static final KeyMapping VISION = new KeyMapping("key.volchonok.vision",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping STRENGTH = new KeyMapping("key.volchonok.strength",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY);
    public static final KeyMapping REGEN = new KeyMapping("key.volchonok.regen",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY);
    public static final KeyMapping ROAR = new KeyMapping("key.volchonok.roar",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, CATEGORY);
    public static final KeyMapping MENU = new KeyMapping("key.volchonok.menu",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, CATEGORY);

    private Keybinds() { }

    public static KeyMapping forAbility(Ability a) {
        return switch (a) {
            case TRANSFORM -> TRANSFORM;
            case CLAWS -> CLAWS;
            case VISION -> VISION;
            case STRENGTH -> STRENGTH;
            case REGEN -> REGEN;
            case ROAR -> ROAR;
        };
    }
}
