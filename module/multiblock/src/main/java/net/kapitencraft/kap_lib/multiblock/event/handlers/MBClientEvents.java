package net.kapitencraft.kap_lib.multiblock.event.handlers;

import net.kapitencraft.kap_lib.multiblock.registry.MBBlockEntityTypes;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.MultiblockStructureConfigurationBlockEntityRenderer;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.client.ConfiguratorItemHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.kapitencraft.kap_lib.multiblock.structure.config.builder.client.ConfiguratorItemHud;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;

@EventBusSubscriber
public class MBClientEvents {
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("kap_lib", "multiblock_configurator"), new ConfiguratorItemHud());
    }


    @SubscribeEvent
    public static void onEntityRenderersRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MBBlockEntityTypes.MULTIBLOCK_STRUCTURE_CONFIG.get(), MultiblockStructureConfigurationBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onInputKey(InputEvent.Key event) {
        if (Minecraft.getInstance().screen != null)
            return;

        ConfiguratorItemHandler.onKeyInput(event.getKey());
    }

    @SubscribeEvent
    public static void onInputMouseScrolling(InputEvent.MouseScrollingEvent event) {
        if (Minecraft.getInstance().screen != null)
            return;

        if (ConfiguratorItemHandler.onMouseScroll((int) event.getScrollDeltaY()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ConfiguratorItemHandler.tick();
    }
}
