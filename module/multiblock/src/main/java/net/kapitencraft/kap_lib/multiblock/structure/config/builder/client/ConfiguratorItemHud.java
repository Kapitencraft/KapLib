package net.kapitencraft.kap_lib.multiblock.structure.config.builder.client;

import net.kapitencraft.kap_lib.multiblock.structure.config.builder.item.ConfigurationTool;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

//necessary technology:
//change blocks in the structure
//add / modify quantifiers
public class ConfiguratorItemHud implements LayeredDraw.Layer {

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        for (ConfigurationTool value : ConfigurationTool.values()) {
            //guiGraphics.fill();
        }
    }
}
