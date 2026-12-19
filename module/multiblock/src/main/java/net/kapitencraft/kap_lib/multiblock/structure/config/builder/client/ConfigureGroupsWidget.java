package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import net.kapitencraft.kap_lib.core.client.gui.screen.RoundedGuiRenderer;
import net.kapitencraft.kap_lib.core.client.widget.ScrollableWidget;
import net.kapitencraft.kap_lib.core.helpers.MathHelper;
import net.kapitencraft.kap_lib.multiblock.structure.config.MultiblockStructureConfiguration;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.MultiblockStructureConfigurationBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConfigureGroupsWidget extends ScrollableWidget {
    private static final Component ADD_TEXT = Component.translatable("cmsb.add");
    private static final Component REMOVE_TEXT = Component.translatable("cmsb.remove");
    private final List<Entry> entries = new ArrayList<>();
    private int selectedIndex = -1;

    public ConfigureGroupsWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage) {
        super(pX, pY, pWidth, pHeight, pMessage);
    }

    public void importFrom(MultiblockStructureConfigurationBlockEntity entity) {
        Map<String, MultiblockStructureConfiguration.BlockGroup> groups = entity.getGroups();
        groups.forEach((s, blockGroup) -> {
            this.entries.add(new Entry(s));
        });
    }

    @Override
    protected void updateScroll(boolean ignoreCursor) {
        this.scrollY = Math.max(-Math.max(0, entries.size() * 20 - (height - 24)), Math.min(0, scrollY));
    }

    @Override
    protected int valueSize(boolean x) {
        return x ? this.width : entries.size() * 20 + 24;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y0 = getY();
        int listHeight = height - 22;
        RoundedGuiRenderer.panel(guiGraphics, x, y0, width, listHeight, 6, 0xFF18232F, 0xFF354657);
        int buttonY = y0 + height - 20;
        drawAction(guiGraphics, ADD_TEXT, x, buttonY, width / 2 - 5, mouseX, mouseY);
        drawAction(guiGraphics, REMOVE_TEXT, x + width / 2 + 5, buttonY, width / 2 - 5, mouseX, mouseY);
        if (entries.isEmpty()) {
            guiGraphics.drawCenteredString(Minecraft.getInstance().font, "No groups", x + width / 2, y0 + 12, 0xFF9DAFBE);
        }
        updateScroll(true);
        guiGraphics.enableScissor(this.getX() + 1, this.getY() + 1, this.getX() + this.getWidth() - 1, this.getY() + this.getHeight() - 23);

        int y = this.getY() + (int) scrollY + 1;
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            if (i == selectedIndex) RoundedGuiRenderer.fill(guiGraphics, getX() + 2, y, width - 8, 19, 4, 0xFF203E49);
            entry.render(guiGraphics, this.getX() + 1, y, mouseX, mouseY);
            y += entry.height();
        }

        guiGraphics.disableScissor();
        int track = listHeight - 8;
        int content = entries.size() * 20;
        if (content > listHeight - 2 && track > 0) {
            int thumb = Math.min(track, Math.max(8, track * (listHeight - 2) / content));
            int offset = Math.round(-scrollY / (content - listHeight + 2) * (track - thumb));
            RoundedGuiRenderer.fill(guiGraphics, x + width - 5, y0 + 4, 3, track, 1, 0xFF354657);
            RoundedGuiRenderer.fill(guiGraphics, x + width - 5, y0 + 4 + offset, 3, thumb, 1, 0xFF56D9E7);
        }
    }

    private void drawAction(GuiGraphics g, Component text, int x, int y, int w, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 20;
        RoundedGuiRenderer.panel(g, x, y, w, 20, 5, hover ? 0xFF203E49 : 0xFF202C39, hover ? 0xFF56D9E7 : 0xFF354657);
        renderScrollingString(g, Minecraft.getInstance().font, text, x + 2, y, x + w - 2, y + 20, 0xFFF0F5FA);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible || button != 0 || !isMouseOver(mouseX, mouseY)) return false;
        int buttonYEnd = this.getY() + this.height;

        if (MathHelper.is2dBetween(mouseX, mouseY, this.getX(), buttonYEnd - 20, this.getX() + width / 2 - 5, buttonYEnd)) {
            //add
            this.entries.add(new Entry("entry" + this.entries.size()));
            return true;
        } else if (MathHelper.is2dBetween(mouseX, mouseY, this.getX() + width / 2 + 5, buttonYEnd - 20, this.getX() + width, buttonYEnd)) {
            //remove
            if (selectedIndex > -1) {
                this.entries.remove(selectedIndex);
                selectedIndex = -1;
                updateScroll(true);
            }
            return true;
        }

        int y = this.getY() + (int) scrollY + 1;
        for (int i = 0; i < this.entries.size(); i++) {
            Entry entry = this.entries.get(i);
            if (mouseY < getY() + height - 22 && mouseY >= y && mouseY < y + entry.height()) {
                this.selectedIndex = i;
                entry.mouseClicked(mouseX - getX(), mouseY - y, button);
                return true;
            }
            y += entry.height();
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private class Entry {
        private String name;
        private boolean extended = false;

        public Entry(String name) {
            this.name = name;
        }

        public void render(GuiGraphics graphics, int x, int y, int mouseX, int mouseY) {
            //graphics.fill(x, y, x + 150, y + 20, -1);
            graphics.drawString(Minecraft.getInstance().font, this.name, x + 2, y + 2, -1);
        }

        public void mouseClicked(double mouseX, double mouseY, int button) {
            int width = ConfigureGroupsWidget.this.width;
            if (mouseY > 0 && mouseY < 10) {
                if (mouseX > 0 && mouseX < width - 10) {
                    this.extended = !this.extended;
                } else {
                    //change name
                }
            }
        }

        public int height() {
            return !extended ? 20 : 20;
        }
    }
}
