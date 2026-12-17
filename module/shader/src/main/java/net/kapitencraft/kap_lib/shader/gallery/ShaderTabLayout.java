package net.kapitencraft.kap_lib.shader.gallery;

import net.kapitencraft.kap_lib.shader.event.custom.client.RegisterShaderGalleryEvent.Group;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * reserves a row of empty slots for each header. the remaining slots use
 * vanilla item picking, scrolling, tooltips and hotbar shortcuts.
 */
@ApiStatus.Internal
public final class ShaderTabLayout {
    private static final Set<ResourceLocation> OPEN = new HashSet<>();
    private static boolean initialized;
    private ResourceLocation reveal;
    private final Map<Integer, Group> headers = new HashMap<>();

    /**
     * refills the menu with the headers and the items of all open groups
     * @return the scroll offset keeping the current row in view
     */
    public float rebuild(CreativeModeInventoryScreen screen, CreativeModeTab tab, float scroll) {
        int first = firstRow(screen, scroll);
        headers.clear();
        var groups = ShaderGallery.groups(tab);
        if (groups.isEmpty()) return scroll;
        if (!initialized) {
            OPEN.add(groups.getFirst().id());
            initialized = true;
        }
        var menu = screen.getMenu();
        var slots = menu.items;
        slots.clear();
        for (Group group : groups) {
            headers.put(slots.size() / 9, group);
            for (int i = 0; i < 9; i++) slots.add(ItemStack.EMPTY);
            if (!OPEN.contains(group.id())) continue;
            if (group.id().equals(reveal)) {
                // Bring the first item row into view when opening the bottom header.
                first = Math.max(first, slots.size() / 9 - 4);
                reveal = null;
            }
            slots.addAll(group.items());
            while (slots.size() % 9 != 0) slots.add(ItemStack.EMPTY);
        }
        int max = slots.size() / 9 - 5;
        float position = max <= 0 ? 0 : Math.min(1f, (float) first / max);
        menu.scrollTo(position);
        return position;
    }

    /**
     * @return the first visible row for the given scroll offset
     */
    private int firstRow(CreativeModeInventoryScreen screen, float scroll) {
        return Math.max(0, Math.round(scroll * ((screen.getMenu().items.size() + 8) / 9 - 5)));
    }

    /**
     * opens or closes the group whose header is at the given mouse position
     * @return whether a header was hit
     */
    public boolean toggle(CreativeModeInventoryScreen screen, float scroll, double x, double y) {
        x -= screen.getGuiLeft() + 8;
        y -= screen.getGuiTop() + 17;
        if (x < 0 || x >= 162 || y < 0 || y >= 90) return false;
        Group group = headers.get(firstRow(screen, scroll) + (int) y / 18);
        if (group == null) return false;
        if (OPEN.add(group.id())) reveal = group.id();
        else OPEN.remove(group.id());
        return true;
    }

    /**
     * draws all visible headers, relative to the top left of the gui
     */
    public void draw(CreativeModeInventoryScreen screen, float scroll, GuiGraphics gui, int mouseX, int mouseY) {
        if (headers.isEmpty()) return;
        var font = Minecraft.getInstance().font;
        int first = firstRow(screen, scroll);
        int x = mouseX - screen.getGuiLeft();
        int y = mouseY - screen.getGuiTop();
        for (int row = 0; row < 5; row++) {
            var group = headers.get(first + row);
            if (group == null) continue;
            int top = 17 + row * 18;
            boolean hovered = x >= 8 && x < 170 && y >= top && y < top + 18;
            boolean open = OPEN.contains(group.id());
            int accent = open ? 0xff73f4cd : 0xffa8baf5;
            gui.fill(8, top, 170, top + 18, 0xff151824);
            gui.fill(9, top + 1, 169, top + 17, hovered ? 0xff424d69 : 0xff272e43);
            gui.fill(9, top + 1, 11, top + 17, accent);
            gui.drawString(font, open ? "-" : "+", 15, top + 5, accent, false);
            gui.drawString(font, font.substrByWidth(group.title(), 113).getString(), 26, top + 5, 0xfff2f5ff, false);
            String count = Integer.toString(group.items().size());
            gui.drawString(font, count, 163 - font.width(count), top + 5, accent, false);
        }
    }
}
