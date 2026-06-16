package com.zhuanz.doomsg.client;

import com.zhuanz.doomsg.ClientConfig;
import com.zhuanz.doomsg.Config;
import com.zhuanz.doomsg.common.Abilities;
import com.zhuanz.doomsg.common.CannonTier;
import com.zhuanz.doomsg.common.CuriosIntegration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Ability HUD: one line per usable cannon slot (showing the弹种 it currently holds, its
 * key, ammo xN/max and a [IIIII] reload bar) plus the standalone blood punch line.
 */
public final class DoomHud {

    private static final int BAR_WIDTH = 10;
    private static final int LINE_H = 11;
    private static final int SKEW = 4;

    private record Entry(String nameKey, KeyMapping km, int ability) {}

    public static final IGuiOverlay OVERLAY = (gui, g, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!Config.MOD_ENABLED.get() || !ClientConfig.HUD_ENABLED.get()) return;

        List<Entry> entries = new ArrayList<>();
        Optional<ItemStack> cannon = CuriosIntegration.getShoulderCannon(mc.player);
        if (cannon.isPresent()) {
            ItemStack c = cannon.get();
            int slots = CannonTier.slotCount(c);
            if (slots > 0) addSlot(entries, c, 0, KeyBinds.SLOT_1);
            if (slots > 1) addSlot(entries, c, 1, KeyBinds.SLOT_2);
            if (slots > 2) addSlot(entries, c, 2, KeyBinds.SLOT_3);
            if (slots > 3) addSlot(entries, c, 3, KeyBinds.SLOT_4);
        }
        entries.add(new Entry("ability.doom_sg.blood_punch", KeyBinds.BLOOD_PUNCH, Abilities.Type.BLOOD_PUNCH.ordinal()));

        int ox = ClientConfig.HUD_X.get();
        int oy = ClientConfig.HUD_Y.get();
        ClientConfig.Anchor anchor = ClientConfig.HUD_ANCHOR.get();
        boolean right = anchor == ClientConfig.Anchor.TOP_RIGHT || anchor == ClientConfig.Anchor.BOTTOM_RIGHT;
        boolean bottom = anchor == ClientConfig.Anchor.BOTTOM_LEFT || anchor == ClientConfig.Anchor.BOTTOM_RIGHT;

        int totalH = entries.size() * LINE_H;
        int y = bottom ? (screenHeight - oy - totalH) : oy;

        for (Entry e : entries) {
            int cur = ClientCharges.currentCharges(e.ability());
            int max = Math.max(1, ClientCharges.maxOf(e.ability()));
            float p = ClientCharges.progress(e.ability());

            Component line = Component.translatable(e.nameKey())
                .append(Component.literal(" [" + e.km().getTranslatedKeyMessage().getString() + "] "))
                .append(Component.literal("x" + cur + "/" + max)
                    .withStyle(cur > 0 ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY))
                .append(Component.literal(" " + bar(p))
                    .withStyle(p >= 1.0F ? ChatFormatting.GREEN : ChatFormatting.GRAY));

            int w = mc.font.width(line);
            int x = right ? (screenWidth - ox - w - SKEW) : ox;   // leave room for the slant on the right edge
            drawFrame(g, x - 3, y - 1, w + 6, LINE_H, lineColor(e.ability()));
            g.drawString(mc.font, line, x, y, cur > 0 ? 0xFFDD55 : 0xFFFFFF, true);
            y += LINE_H;
        }
    };

    private static void addSlot(List<Entry> entries, ItemStack cannon, int slot, KeyMapping km) {
        ItemStack item = CuriosIntegration.itemInSlot(cannon, slot);
        Optional<Abilities.Type> type = Abilities.forSlotItem(item);
        type.ifPresent(t -> entries.add(new Entry(abilityKey(t), km, t.ordinal())));
    }

    private static String abilityKey(Abilities.Type t) {
        return switch (t) {
            case FRAG -> "ability.doom_sg.frag";
            case ICE -> "ability.doom_sg.ice";
            case FLAME -> "ability.doom_sg.flame";
            case ENDER -> "ability.doom_sg.ender";
            case DRAGON_BREATH -> "ability.doom_sg.dragon";
            case BLOOD_PUNCH -> "ability.doom_sg.blood_punch";
            case WITHER_STAR -> "ability.doom_sg.wither_star";
            case SMOKE_BOMB -> "ability.doom_sg.smoke_bomb";
            case BLACK_HOLE -> "ability.doom_sg.black_hole";
        };
    }

    private static String bar(float progress) {
        int filled = Math.round(progress * BAR_WIDTH);
        if (filled < 0) filled = 0;
        if (filled > BAR_WIDTH) filled = BAR_WIDTH;
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < BAR_WIDTH; i++) sb.append(i < filled ? 'I' : ' ');
        return sb.append(']').toString();
    }

    /** A slanted (parallelogram) colored frame behind a HUD row: faint fill + opaque border. */
    private static void drawFrame(GuiGraphics g, int left, int top, int w, int h, int rgb) {
        int fill = (rgb & 0x00FFFFFF) | 0x40000000;     // ~25% alpha tint
        int border = (rgb & 0x00FFFFFF) | 0xFF000000;   // opaque edge
        for (int row = 0; row < h; row++) {
            int off = Math.round((float) SKEW * (h - 1 - row) / (h - 1));   // top rows pushed right
            int x1 = left + off;
            int x2 = left + off + w;
            g.fill(x1, top + row, x2, top + row + 1, fill);
            if (row == 0 || row == h - 1) {
                g.fill(x1, top + row, x2, top + row + 1, border);           // top / bottom edge
            } else {
                g.fill(x1, top + row, x1 + 1, top + row + 1, border);       // left slanted edge
                g.fill(x2 - 1, top + row, x2, top + row + 1, border);       // right slanted edge
            }
        }
    }

    /** Per-ammo frame color (by Type ordinal). */
    private static int lineColor(int ability) {
        return switch (ability) {
            case 0 -> 0xFFA000; // FRAG     orange
            case 1 -> 0x3380FF; // ICE      blue
            case 2 -> 0xFF3030; // FLAME    red
            case 3 -> 0xA020F0; // ENDER    purple
            case 4 -> 0xFFFFFF; // BLOOD_PUNCH white
            case 5 -> 0xFF80C0; // DRAGON   pink
            case 6 -> 0x404040; // WITHER_STAR black (dark gray so the border stays visible)
            case 7 -> 0x9A9A9A; // SMOKE_BOMB gray
            case 8 -> 0xC000FF; // BLACK_HOLE violet
            default -> 0xFFFFFF;
        };
    }

    private DoomHud() {}
}
