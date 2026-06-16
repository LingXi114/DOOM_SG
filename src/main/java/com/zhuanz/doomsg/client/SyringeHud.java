package com.zhuanz.doomsg.client;

import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.CuriosIntegration;
import com.zhuanz.doomsg.common.SyringeLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Med Syringe selection HUD: a 3-potion vertical "scroll" on the right edge of the screen with a
 * triangle cursor marking the currently selected potion. Only shown while a loaded syringe is worn.
 * The selected (centre) row is drawn full-size and opaque; the neighbouring rows are scaled down and
 * faded so the selection reads at a glance. Up/Down cycle the selection (see {@link KeyBinds}).
 */
public final class SyringeHud {

    private static final float UNSEL_SCALE = 0.78f;  // non-selected rows are smaller
    private static final float UNSEL_ALPHA = 0.6f;   // ...and more transparent (kept readable)

    public static final IGuiOverlay OVERLAY = (gui, g, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!Config.MOD_ENABLED.get()) return;

        Optional<ItemStack> opt = CuriosIntegration.getSyringe(mc.player);
        if (opt.isEmpty()) return;
        ItemStack syringe = opt.get();
        ItemStackHandler h = SyringeLogic.readHandler(syringe);
        int[] loaded = SyringeLogic.loadedSlots(h);
        if (loaded.length == 0) return;

        int sel = SyringeLogic.getSelected(syringe);
        int pos = 0;
        for (int i = 0; i < loaded.length; i++) if (loaded[i] == sel) { pos = i; break; }

        // Decide which rows (offset d, slot index) to draw, avoiding duplicates when < 3 loaded.
        List<int[]> rows = new ArrayList<>();
        if (loaded.length == 1) {
            rows.add(new int[]{0, loaded[0]});
        } else if (loaded.length == 2) {
            rows.add(new int[]{0, loaded[pos]});
            rows.add(new int[]{-1, loaded[Math.floorMod(pos + 1, 2)]}); // 2nd row above, for balance
        } else {
            for (int d = -1; d <= 1; d++) rows.add(new int[]{d, loaded[Math.floorMod(pos + d, loaded.length)]});
        }

        Font font = mc.font;
        int barW = 104, barH = 18, rowH = 20;
        int x = screenWidth - barW - 8;
        int cy = screenHeight / 2 - 10;        // y of the centre (selected) row

        for (int[] row : rows) {
            int d = row[0];
            ItemStack potion = h.getStackInSlot(row[1]);
            if (potion.isEmpty()) continue;
            int rowY = cy + d * rowH;
            boolean center = d == 0;
            float alpha = center ? 1f : UNSEL_ALPHA;
            float scale = center ? 1f : UNSEL_SCALE;

            // Scale each row about its own centre so it shrinks in place without drifting.
            float bcx = (x - 2) + barW / 2f;
            float bcy = (rowY - 1) + barH / 2f;
            g.pose().pushPose();
            g.pose().translate(bcx, bcy, 0);
            g.pose().scale(scale, scale, 1f);
            g.pose().translate(-bcx, -bcy, 0);

            // background bar — keep a solid dark backing even on faded rows so the dimmed text
            // always has contrast (only the text + icon fade, not the backing).
            g.fill(x - 2, rowY - 1, x - 2 + barW, rowY - 1 + barH,
                center ? 0xD0401015 : 0xB0000000);
            if (center) { // bright frame on the selected row
                g.fill(x - 2, rowY - 1, x - 2 + barW, rowY, 0xFFFF5050);
                g.fill(x - 2, rowY - 1 + barH - 1, x - 2 + barW, rowY - 1 + barH, 0xFFFF5050);
            }

            g.renderItem(potion, x, rowY);
            if (!center) {
                // renderItem draws the icon at z=150; a plain scrim at z~0 would render BEHIND it and
                // do nothing. Lift the fade scrim above the item (vanilla item decorations sit at
                // z=200) so the icon actually dims, then drop back.
                g.pose().pushPose();
                g.pose().translate(0, 0, 250);
                g.fill(x, rowY, x + 16, rowY + 16, withAlpha(0xFF0A0508, 1f - alpha));
                g.pose().popPose();
            }

            String name = potion.getHoverName().getString();
            if (font.width(name) > barW - 26) {
                while (name.length() > 1 && font.width(name + "…") > barW - 26) name = name.substring(0, name.length() - 1);
                name = name + "…";
            }
            int nameColor = center ? 0xFFFFFFFF : withAlpha(0xFFC8C8C8, alpha);
            g.drawString(font, name, x + 20, rowY + 5, nameColor, true);
            if (potion.getCount() > 1) {
                String c = "x" + potion.getCount();
                int cColor = center ? 0xFFFFD0D0 : withAlpha(0xFFFFD0D0, alpha);
                g.drawString(font, c, x + barW - font.width(c) - 2, rowY + 5, cColor, true);
            }

            g.pose().popPose();
        }

        // Right-pointing triangle cursor, apex toward the bar, vertically centred on the selected row.
        // Drawn outside the per-row transform so it always stays full-size and fully opaque.
        int size = 5;
        int apexX = x - 4;
        int py = cy + 8;
        for (int k = 0; k <= size; k++) {
            int colX = apexX - size + k;
            int half = size - k;
            g.fill(colX, py - half, colX + 1, py + half + 1, 0xFFFF3030);
        }
    };

    /** Returns {@code argb} with its alpha channel multiplied by {@code mul} (clamped to 0-255). */
    private static int withAlpha(int argb, float mul) {
        int a = Math.round(((argb >>> 24) & 0xFF) * mul);
        a = Math.max(0, Math.min(255, a));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    private SyringeHud() {}
}
