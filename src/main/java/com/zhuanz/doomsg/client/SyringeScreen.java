package com.zhuanz.doomsg.client;

import com.zhuanz.doomsg.common.SyringeLogic;
import com.zhuanz.doomsg.inventory.SyringeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Loading GUI for the Med Syringe. Like the cannon screen, drawn with fill() — no PNG required. */
public class SyringeScreen extends AbstractContainerScreen<SyringeMenu> {

    public SyringeScreen(SyringeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 186;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // panel
        g.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xD0201418);
        // border
        g.fill(x, y, x + this.imageWidth, y + 1, 0xFF000000);
        g.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, 0xFF000000);
        g.fill(x, y, x + 1, y + this.imageHeight, 0xFF000000);
        g.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, 0xFF000000);

        // slot squares
        for (int i = 0; i < this.menu.slots.size(); i++) {
            Slot slot = this.menu.slots.get(i);
            int sx = x + slot.x;
            int sy = y + slot.y;
            // the first SLOTS entries are the syringe's own slots; tint them red
            boolean syringeSlot = i < SyringeLogic.SLOTS;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, syringeSlot ? 0xFF8B5050 : 0xFF8B8B8B);
            g.fill(sx, sy, sx + 16, sy + 16, syringeSlot ? 0xFF3A2326 : 0xFF373737);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFFFFF, false);
        g.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFFFFF, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);
    }
}
