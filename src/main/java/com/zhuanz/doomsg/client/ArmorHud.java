package com.zhuanz.doomsg.client;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.Locale;

/**
 * Custom-armor (shield) indicator above the left end of the health bar: an armor-shard icon plus a
 * green parallelogram gauge that fills with solid green in proportion to current shield / max shield
 * (the empty part is a faint translucent slot). Hidden when shield is zero. Fed by {@link ClientArmor}.
 */
public final class ArmorHud {

    public static final IGuiOverlay OVERLAY = (gui, g, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!Config.MOD_ENABLED.get()) return;

        float armor = ClientArmor.armor();
        if (armor <= 0.0f) return;
        float max = Math.max(1.0f, ClientArmor.max());
        float pct = Math.max(0f, Math.min(1f, armor / max));

        int x = screenWidth / 2 - 91;
        int y = screenHeight - 59;

        g.renderItem(new ItemStack(ModItems.ARMOR_SHARD.get()), x, y);
        drawBar(g, x + 19, y + 4, 72, 8, pct);
        g.drawString(mc.font, String.format(Locale.ROOT, "%.1f", armor), x + 23, y + 5, 0xFFFFFF, true);
    };

    /** A green parallelogram gauge: translucent slot, solid-green fill up to {@code pct}, green border. */
    private static void drawBar(GuiGraphics g, int left, int top, int w, int h, float pct) {
        int border = 0xFF22FF22;     // green border
        int fill = 0xFF22DD22;       // solid green fill
        int bg = 0x66103010;         // faint translucent empty slot
        int skew = 3;
        int innerW = w - 2;
        int fillW = Math.round(innerW * pct);
        for (int row = 0; row < h; row++) {
            int off = skew * (h - 1 - row) / (h - 1);
            int x1 = left + off;
            int x2 = left + off + w;
            if (row == 0 || row == h - 1) {
                g.fill(x1, top + row, x2, top + row + 1, border);                          // top / bottom edge
            } else {
                g.fill(x1, top + row, x1 + 1, top + row + 1, border);                      // left edge
                g.fill(x2 - 1, top + row, x2, top + row + 1, border);                      // right edge
                g.fill(x1 + 1, top + row, x2 - 1, top + row + 1, bg);                       // empty slot
                if (fillW > 0) g.fill(x1 + 1, top + row, x1 + 1 + fillW, top + row + 1, fill); // solid fill by pct
            }
        }
    }

    private ArmorHud() {}
}
