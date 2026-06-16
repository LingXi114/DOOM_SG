package com.zhuanz.doomsg.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class KeyBinds {

    public static final String CATEGORY = "key.categories.doom_sg";

    // Keys are bound to the cannon's 3 config slots, not to fixed abilities: each slot
    // fires whatever弹种 is loaded in it. Slot 1 defaults to the middle mouse button.
    public static final KeyMapping SLOT_1 = new KeyMapping(
        "key.doom_sg.slot_1", KeyConflictContext.IN_GAME,
        InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_MIDDLE, CATEGORY);
    public static final KeyMapping SLOT_2 = make("key.doom_sg.slot_2", GLFW.GLFW_KEY_X);
    public static final KeyMapping SLOT_3 = make("key.doom_sg.slot_3", GLFW.GLFW_KEY_C);
    // 4th slot is only usable once the cannon is maxed; key defaults to B (unbound in vanilla).
    public static final KeyMapping SLOT_4 = make("key.doom_sg.slot_4", GLFW.GLFW_KEY_B);

    // Blood punch is standalone (not slot-bound).
    public static final KeyMapping BLOOD_PUNCH = make("key.doom_sg.blood_punch", GLFW.GLFW_KEY_V);

    // Med Syringe: cycle the selected potion (up/down) and inject.
    public static final KeyMapping SYRINGE_UP = make("key.doom_sg.syringe_up", GLFW.GLFW_KEY_UP);
    public static final KeyMapping SYRINGE_DOWN = make("key.doom_sg.syringe_down", GLFW.GLFW_KEY_DOWN);
    public static final KeyMapping SYRINGE_INJECT = make("key.doom_sg.syringe_inject", GLFW.GLFW_KEY_N);

    private static KeyMapping make(String id, int key) {
        return new KeyMapping(id, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, key, CATEGORY);
    }

    private KeyBinds() {}
}
