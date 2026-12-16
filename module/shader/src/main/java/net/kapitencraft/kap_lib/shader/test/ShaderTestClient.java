package net.kapitencraft.kap_lib.shader.test;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.kapitencraft.kap_lib.shader.ShaderModule;
import net.kapitencraft.kap_lib.shader.event.custom.client.RegisterChunkBufferLayersEvent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterNamedRenderTypesEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;

@EventBusSubscriber(modid = ShaderModule.MODULE_ID, value = Dist.CLIENT)
public final class ShaderTestClient {
    private static List<TestRenderType> layers = List.of();

    // Posted while RenderType initializes, so base layers are only looked up when drawing.
    @SubscribeEvent
    public static void layers(RegisterChunkBufferLayersEvent event) {
        layers = List.of(
                new TestRenderType("prism", RenderType::solid, false),
                new TestRenderType("ember", RenderType::cutout, false),
                new TestRenderType("jelly", RenderType::solid, false),
                new TestRenderType("rift", RenderType::solid, false),
                // Last, so it blends over the opaque layers.
                new TestRenderType("aurora", RenderType::solid, true)
        );
        layers.forEach(event::register);
    }

    @SubscribeEvent
    public static void namedLayers(RegisterNamedRenderTypesEvent event) {
        for (TestRenderType layer : layers) {
            event.register(ShaderTestBlocks.id(layer.id), layer, layer.translucent
                    ? RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS)
                    : RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
        }
    }

    @SubscribeEvent
    public static void shaders(RegisterShadersEvent event) throws IOException {
        for (TestRenderType layer : layers) {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ShaderTestBlocks.id(layer.id),
                    DefaultVertexFormat.BLOCK), loaded -> layer.shader = loaded);
        }
    }

    private static final class TestRenderType extends RenderType {
        private final String id;
        private final boolean translucent;
        private final Supplier<RenderType> base;
        private ShaderInstance shader;

        private TestRenderType(String id, Supplier<RenderType> base, boolean translucent) {
            super("kaplib_" + id, DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 4096, false, translucent,
                    () -> {}, () -> {});
            this.id = id;
            this.base = base;
            this.translucent = translucent;
        }

        @Override
        public void setupRenderState() {
            base.get().setupRenderState();
            RenderSystem.setShader(() -> shader);
            if (translucent) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
            }
        }

        @Override
        public void clearRenderState() {
            if (translucent) RenderSystem.disableBlend();
            base.get().clearRenderState();
        }
    }
}
