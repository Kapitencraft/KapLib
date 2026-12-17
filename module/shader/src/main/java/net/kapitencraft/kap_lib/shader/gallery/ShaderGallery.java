package net.kapitencraft.kap_lib.shader.gallery;

import net.kapitencraft.kap_lib.shader.ShaderModule;
import net.kapitencraft.kap_lib.shader.event.custom.client.RegisterShaderGalleryEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

/**
 * development tab shared by KapLib and mods using the shader library.
 * the creative search index always receives the full list, regardless of collapsed groups.
 */
@ApiStatus.Internal
@EventBusSubscriber(modid = ShaderModule.MODULE_ID)
public final class ShaderGallery {
    private static CreativeModeTab tab;
    private static List<RegisterShaderGalleryEvent.Group> groups = List.of();

    /**
     * @return the groups of the gallery, or an empty list for any other tab
     */
    static List<RegisterShaderGalleryEvent.Group> groups(CreativeModeTab current) {
        return current == tab ? groups : List.of();
    }

    /**
     * registers the gallery tab. does nothing in production
     */
    @SubscribeEvent
    public static void register(RegisterEvent event) {
        if (FMLEnvironment.production) return;
        event.register(Registries.CREATIVE_MODE_TAB, registry -> {
            tab = CreativeModeTab.builder().title(Component.translatable("itemGroup.kap_lib_shader.gallery"))
                    .icon(() -> groups.isEmpty() ? Items.END_CRYSTAL.getDefaultInstance()
                            : groups.getFirst().items().getFirst().copy())
                    .displayItems(ShaderGallery::populate).build();
            registry.register(ResourceLocation.fromNamespaceAndPath(ShaderModule.MODULE_ID, "gallery"), tab);
        });
    }

    /**
     * collects the groups of all mods and adds their items to the tab
     */
    private static void populate(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        var event = new RegisterShaderGalleryEvent();
        ModLoader.postEvent(event);
        groups = event.groups();
        for (var group : groups) group.items().forEach(output::accept);
    }
}
