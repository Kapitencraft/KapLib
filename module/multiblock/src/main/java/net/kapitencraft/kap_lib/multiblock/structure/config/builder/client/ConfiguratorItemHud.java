package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.kapitencraft.kap_lib.core.client.gui.screen.RoundedGuiRenderer;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.item.ConfigurationTool;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * shows the selected tool, the connection and the current selection while the tool menu of the configurator is open
 */
public class ConfiguratorItemHud implements LayeredDraw.Layer {
    private static final Component DISCONNECTED = Component.translatable("mb.structure.configurator.menu.disconnected");
    private static final Component SCROLL = Component.translatable("mb.structure.configurator.menu.scroll");
    private static final Component AXIS = Component.translatable("mb.structure.configurator.menu.axis");
    private static final Component BLOCK = Component.translatable("mb.structure.configurator.menu.block");
    private static final Component NONE = Component.translatable("mb.structure.configurator.menu.none");
    private static final Component UNNAMED = Component.translatable("mb.structure.configurator.menu.unnamed");

    private static final int HEIGHT = 60;
    private static final int PADDING = 8;
    private static final int GAP = 8;
    private static final int TITLE_OFFSET = 6;
    private static final int DOT_SIZE = 5;
    private static final int SLOT_SIZE = 18;
    private static final int SLOT_SPACING = 3;
    private static final int SLOT_Y = 34;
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
        float dt = Math.clamp(deltaTracker.getRealtimeDeltaTicks() / 20F, 0F, 0.1F);
        selection = Mth.lerp(1F - (float) Math.exp(-SELECTION_SPEED * dt), selection, index);
        openness = Mth.lerp(1F - (float) Math.exp(-OPEN_SPEED * dt), openness, open ? 1F : 0F);
        if (!open && openness < 0.01F) {
            openness = 0;
            return;
        }

        Font font = mc.font;
        Component axis = axis(ConfiguratorItemHandler.getSelectedAxis());
        Component block = pos(ConfiguratorItemHandler.getSelectedBlockPosition());
        int slots = tools.length * (SLOT_SIZE + SLOT_SPACING) - SLOT_SPACING;
        Component structure = structure();
        Component anchor = pos(ConfiguratorItemHandler.getAnchorPosition());
        int labelWidth = Math.max(font.width(AXIS), font.width(BLOCK)) + GAP;
        int valueWidth = Math.max(font.width(axis), font.width(block));
        int width = width(font, tools, labelWidth + valueWidth + GAP + font.width(SCROLL) + GAP + slots, status(font, structure, anchor));

        //keep full pixels, otherwise the text changes its look whenever the panel moves
        int bottom = Math.max(mc.gui.leftHeight, mc.gui.rightHeight) + 2;
        int x = (g.guiWidth() - width) / 2;
        int y = g.guiHeight() - bottom - HEIGHT + Math.round((1F - openness) * 8F);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);

        RoundedGuiRenderer.shadow(g, 0, 0, width, HEIGHT, 7);
        RoundedGuiRenderer.panel(g, 0, 0, width, HEIGHT, 7, BG, BORDER);

        RoundedGuiRenderer.fill(g, PADDING, 7, 2, 19, 1, ACCENT);
        g.drawString(font, tool.getDisplayName(), PADDING + TITLE_OFFSET, 7, TEXT, false);
        g.drawString(font, tool.getDescription(), PADDING + TITLE_OFFSET, 18, MUTED, false);
        renderStatus(g, font, width - PADDING, structure, anchor, counter(index, tools.length));
        g.fill(PADDING, 30, width - PADDING, 31, BORDER);

        boolean quantifiers = tool == ConfigurationTool.MODIFY_QUANTIFIERS;
        renderRow(g, font, quantifiers ? AXIS : BLOCK, quantifiers ? axis : block, labelWidth, SLOT_Y + 5);
        int slotX = width - PADDING - slots;
        g.drawString(font, SCROLL, slotX - GAP - font.width(SCROLL), SLOT_Y + 5, MUTED, false);
        renderTools(g, tools, slotX);
        pose.popPose();
    }

    /**
     * measures the texts of all tools, so switching between them doesn't resize the panel
     * @param selectionWidth the width of the row showing the selection and the tools
     * @param statusWidth the width of the connection status, without the tool counter
     */
    private static int width(Font font, ConfigurationTool[] tools, int selectionWidth, int statusWidth) {
        int status = statusWidth + GAP + font.width(counter(tools.length - 1, tools.length));
        int content = selectionWidth;
        for (ConfigurationTool tool : tools) {
            content = Math.max(content, TITLE_OFFSET + font.width(tool.getDisplayName()) + GAP + status);
            content = Math.max(content, TITLE_OFFSET + font.width(tool.getDescription()));
        }
        return content + 2 * PADDING;
    }

    /**
     * @return the width of the connection status, including the dot
     */
    private static int status(Font font, Component structure, Component anchor) {
        int connected = font.width(structure) + GAP + font.width(anchor);
        return DOT_SIZE + 3 + (ConfiguratorItemHandler.isConnected() ? connected : font.width(DISCONNECTED));
    }

    private static void renderStatus(GuiGraphics g, Font font, int right, Component structure, Component anchor, String counter) {
        boolean connected = ConfiguratorItemHandler.isConnected();
        int color = connected ? 0xFF65D98B : 0xFFE16B75;
        int x = right - font.width(counter);
        g.drawString(font, counter, x, 7, MUTED, false);
        if (connected) {
            x -= GAP + font.width(anchor);
            g.drawString(font, anchor, x, 7, MUTED, false);
            x -= GAP + font.width(structure);
            g.drawString(font, structure, x, 7, color, false);
        } else {
            x -= GAP + font.width(DISCONNECTED);
            g.drawString(font, DISCONNECTED, x, 7, color, false);
        }
        RoundedGuiRenderer.fill(g, x - 3 - DOT_SIZE, 8, DOT_SIZE, DOT_SIZE, 2, color);
    }

    private static void renderRow(GuiGraphics g, Font font, Component label, Component value, int labelWidth, int y) {
        g.drawString(font, label, PADDING, y, MUTED, false);
        g.drawString(font, value, PADDING + labelWidth, y, TEXT, false);
    }

    private void renderTools(GuiGraphics g, ConfigurationTool[] tools, int x) {
        for (int i = 0; i < tools.length; i++) {
            int slotX = x + i * (SLOT_SIZE + SLOT_SPACING);
            float active = Math.clamp(1F - Math.abs(selection - i), 0F, 1F);
            RoundedGuiRenderer.panel(g, slotX, SLOT_Y, SLOT_SIZE, SLOT_SIZE, 4, mix(0xFF202C39, 0xFF203E49, active), mix(BORDER, ACCENT, active));
            g.renderItem(tools[i].getIcon(), slotX + 1, SLOT_Y + 1);
        }
        int barX = x + Math.round(selection * (SLOT_SIZE + SLOT_SPACING));
        g.fill(barX + 3, SLOT_Y + SLOT_SIZE + 2, barX + SLOT_SIZE - 3, SLOT_Y + SLOT_SIZE + 3, ACCENT);
    }

    private static String counter(int index, int count) {
        return (index + 1) + "/" + count;
    }

    private static Component structure() {
        String name = ConfiguratorItemHandler.getStructureName();
        return name == null ? UNNAMED : Component.literal(name);
    }

    private static Component pos(BlockPos pos) {
        return pos == null ? NONE : Component.literal(pos.toShortString());
    }

    private static Component axis(Direction.Axis axis) {
        return axis == null ? NONE : Component.literal(axis.name());
    }

    private static int mix(int a, int b, float t) {
        int result = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            result |= Math.round(Mth.lerp(t, (float) ((a >>> shift) & 255), (float) ((b >>> shift) & 255))) << shift;
        }
        return result;
    }
}
