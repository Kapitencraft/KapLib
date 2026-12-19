package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kapitencraft.kap_lib.core.client.gui.screen.RoundedGuiRenderer;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.item.ConfigurationTool;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import java.util.Locale;

public class ConfiguratorItemHud implements LayeredDraw.Layer {
    private static final int BOTTOM_OFFSET = 38;
    private static final int PANEL_WIDTH = 210;
    private static final float HUD_SCALE = 0.75F;
    private static final int PANEL_HEIGHT = 86;
    private static final int INFO_HEIGHT = 76;
    private static final int SLOT_SIZE = 34;
    private static final int SLOT_SPACING = 8;
    private static final int BG = 0xF0121A24;
    private static final int BORDER = 0xFF354657;
    private static final int ACCENT = 0xFF56D9E7;
    private static final int TEXT = 0xFFF0F5FA;
    private static final int MUTED = 0xFF9DAFBE;
    private static final float SELECTION_SPEED = 18F;
    private static final float OPEN_SPEED = 16F;
    private float selection, openness;

    @Override
    public void render(GuiGraphics g, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (!ConfiguratorItemHandler.isHoldingConfigurator() || mc.screen != null || mc.options.hideGui) {
            openness = 0;
            return;
        }
        boolean open = ConfiguratorItemHandler.isMenuOpen();
        ConfigurationTool[] tools = ConfigurationTool.values();
        ConfigurationTool tool = ConfiguratorItemHandler.getTool();
        int index = tool.ordinal();
        if (openness < 0.01F) {
            if (!open) return;
            selection = index;
        }
        float dt = Mth.clamp(deltaTracker.getRealtimeDeltaTicks() / 20F, 0F, 0.1F);
        selection = Mth.lerp(1F - (float)Math.exp(-SELECTION_SPEED * dt), selection, index);
        openness = Mth.lerp(1F - (float)Math.exp(-OPEN_SPEED * dt), openness, open ? 1F : 0F);
        if (!open && openness < 0.01F) { openness = 0; return; }
        int content = tools.length * SLOT_SIZE + (tools.length - 1) * SLOT_SPACING;
        Font font = mc.font;
        Component header = Component.translatable("mb.structure.configurator.menu.header");
        String counter = String.format(Locale.ROOT, "TOOL %02d/%02d", index + 1, tools.length);
        String anchor = pos(ConfiguratorItemHandler.getAnchorPosition());
        var axis = ConfiguratorItemHandler.getSelectedAxis();
        String label = tool == ConfigurationTool.MODIFY_QUANTIFIERS ? "Selected Axis" : "Selected Block";
        String value = tool == ConfigurationTool.MODIFY_QUANTIFIERS
                ? (axis == null ? "None" : axis.name())
                : pos(ConfiguratorItemHandler.getSelectedBlockPosition());
        int w = Math.max(PANEL_WIDTH, content + 20);
        w = Math.max(w, font.width(header) + 20);
        w = Math.max(w, font.width(tool.getDisplayName()) + 24);
        w = Math.max(w, font.width(tool.getDescription()) + 24);
        w = Math.max(w, font.width("Disconnected") + font.width(counter) + 40);
        w = Math.max(w, font.width("Anchor") + font.width(anchor) + 30);
        w = Math.max(w, font.width(label) + font.width(value) + 30);
        int total = PANEL_HEIGHT + 5 + INFO_HEIGHT;
        float scale = Math.min(HUD_SCALE, Math.min((g.guiWidth() - 12F) / w, (g.guiHeight() - BOTTOM_OFFSET - 6F) / (total + 16F)));
        if (scale <= 0) return;
        PoseStack pose = g.pose();
        pose.pushPose();
        try {
            pose.translate(g.guiWidth() / 2F - w * scale / 2F, g.guiHeight() - BOTTOM_OFFSET - total * scale + (1F - openness) * 12F, 0);
            pose.scale(scale, scale, 1F);
            g.drawCenteredString(font, header, w / 2, -13, MUTED);
            panel(g, 0, 0, w, PANEL_HEIGHT);
            boolean connected = ConfiguratorItemHandler.isConnected();
            int status = connected ? 0xFF65D98B : 0xFFE16B75;
            RoundedGuiRenderer.fill(g, 10, 10, 6, 6, 3, status);
            g.drawString(font, connected ? "Connected" : "Disconnected", 20, 9, status, false);
            g.drawString(font, counter, w - 10 - font.width(counter), 9, MUTED, false);
            for (int i = 0; i < tools.length; i++) {
                int x = (w - content) / 2 + i * (SLOT_SIZE + SLOT_SPACING);
                float active = Mth.clamp(1F - Math.abs(selection - i), 0F, 1F);
                int y = 25 - Math.round(active * 2);
                RoundedGuiRenderer.panel(g, x, y, SLOT_SIZE, SLOT_SIZE, 7, mix(0xFF202C39, 0xFF203E49, active), mix(BORDER, ACCENT, active));
                g.renderItem(tools[i].getIcon(), x + 9, y + 9);
            }
            int track = w - 28;
            int thumb = Math.clamp(track / tools.length, 12, track);
            int tx = 14 + Math.round((tools.length == 1 ? 0 : selection / (tools.length - 1)) * (track - thumb));
            RoundedGuiRenderer.fill(g, 14, 67, track, 4, 2, 0xFF293744);
            for (int i = 1; i < tools.length; i++) {
                int marker = 14 + track * i / tools.length;
                g.fill(marker, 67, marker + 1, 71, BORDER);
            }
            RoundedGuiRenderer.fill(g, tx - 1, 66, thumb + 2, 6, 3, 0x3056D9E7);
            RoundedGuiRenderer.fill(g, tx, 67, thumb, 3, 2, ACCENT);
            g.drawCenteredString(font, "SCROLL TO CYCLE", w / 2, 75, MUTED);
            int y = PANEL_HEIGHT + 5;
            panel(g, 0, y, w, INFO_HEIGHT);
            RoundedGuiRenderer.fill(g, 6, y + 8, 3, 21, 1, ACCENT);
            g.drawString(font, tool.getDisplayName(), 14, y + 7, TEXT, false);
            g.drawString(font, tool.getDescription(), 14, y + 19, MUTED, false);
            g.fill(10, y + 33, w - 10, y + 34, BORDER);
            row(g, font, "Anchor", anchor, y + 40, w);
            row(g, font, label, value, y + 52, w);
        } finally { pose.popPose(); }
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        RoundedGuiRenderer.shadow(g, x, y, w, h, 10);
        RoundedGuiRenderer.panel(g, x, y, w, h, 10, BG, BORDER);
    }

    private static void row(GuiGraphics g, Font f, String label, String value, int y, int w) {
        g.drawString(f, label, 10, y, MUTED, false);
        g.drawString(f, value, w - 10 - f.width(value), y, TEXT, false);
    }

    private static String pos(BlockPos p) {
        return p == null ? "None" : p.getX() + ", " + p.getY() + ", " + p.getZ();
    }

    private static int mix(int a, int b, float t) {
        int result = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            result |= Math.round(Mth.lerp(t, (float)((a >>> shift) & 255), (float)((b >>> shift) & 255))) << shift;
        }
        return result;
    }
}
