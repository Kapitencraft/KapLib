package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import net.minecraft.client.gui.GuiGraphics;

public final class RoundedGuiRenderer {
    private RoundedGuiRenderer() {}

    public static void fill(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
            g.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, color);
        }
        if (h > 2 * r) g.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, int r, int bg, int border) {
        fill(g, x, y, w, h, r, border);
        fill(g, x + 1, y + 1, w - 2, h - 2, r - 1, bg);
    }

    public static void shadow(GuiGraphics g, int x, int y, int w, int h, int r) {
        fill(g, x - 2, y + 2, w + 4, h + 4, r + 2, 0x18000000);
        fill(g, x, y + 3, w, h, r, 0x30000000);
    }
}
