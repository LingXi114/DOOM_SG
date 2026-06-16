package com.zhuanz.doomsg;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client-only config: HUD placement. */
public final class ClientConfig {

    public enum Anchor { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.EnumValue<Anchor> HUD_ANCHOR;
    public static final ForgeConfigSpec.IntValue HUD_X;
    public static final ForgeConfigSpec.IntValue HUD_Y;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("DOOM SG ability HUD.").push("hud");
        HUD_ENABLED = b.comment("Show the ability HUD.").translation("doom_sg.config.hud.enabled").define("enabled", true);
        HUD_ANCHOR = b.comment("Which screen corner to anchor the HUD to.").translation("doom_sg.config.hud.anchor").defineEnum("anchor", Anchor.BOTTOM_LEFT);
        HUD_X = b.comment("Horizontal offset (pixels) from the anchor corner.").translation("doom_sg.config.hud.offsetX").defineInRange("offsetX", 6, 0, 10000);
        HUD_Y = b.comment("Vertical offset (pixels) from the anchor corner.").translation("doom_sg.config.hud.offsetY").defineInRange("offsetY", 8, 0, 10000);
        b.pop();

        SPEC = b.build();
    }

    private ClientConfig() {}
}
