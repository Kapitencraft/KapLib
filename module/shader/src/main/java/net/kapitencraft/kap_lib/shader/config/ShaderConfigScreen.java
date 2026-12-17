package net.kapitencraft.kap_lib.shader.config;

import net.kapitencraft.kap_lib.shader.ShaderModule;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * exposes the shader client config in the NeoForge mods menu
 */
@Mod(value = ShaderModule.MODULE_ID, dist = Dist.CLIENT)
public class ShaderConfigScreen {
    public ShaderConfigScreen(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigurationScreen(container, parent));
    }
}
