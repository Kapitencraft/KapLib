package net.kapitencraft.kap_lib.shader.test;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.kapitencraft.kap_lib.shader.ConnectedBlockModel;
import net.kapitencraft.kap_lib.shader.ShaderModule;
import net.kapitencraft.kap_lib.shader.config.ShaderModuleClientConfig;
import net.kapitencraft.kap_lib.shader.event.custom.client.RegisterChunkBufferLayersEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterNamedRenderTypesEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;

/**
 * registers the chunk layers, shaders and models of the shader test blocks
 */
@EventBusSubscriber(modid = ShaderModule.MODULE_ID, value = Dist.CLIENT)
public final class ShaderTestClient {
    private static List<TestRenderType> layers = List.of();

    /**
     * hides the selection outline of shader blocks when disabled in the config
     */
    @SubscribeEvent
    public static void highlight(RenderHighlightEvent.Block event) {
        if (FMLEnvironment.production || ShaderModuleClientConfig.SELECTION_OUTLINE.get()) return;
        var level = Minecraft.getInstance().level;
        if (level != null && ShaderTestBlocks.isShaderBlock(level.getBlockState(event.getTarget().getBlockPos()).getBlock()))
            event.setCanceled(true);
    }

    /**
     * wraps the models of all shader blocks. connects the grate texture and the procedural aurora rim on placed blocks
     */
    @SubscribeEvent
    public static void connect(ModelEvent.ModifyBakingResult event) {
        if (FMLEnvironment.production) return;
        event.getModels().replaceAll((key, model) -> {
            if (!key.id().getNamespace().equals("test")) return model;
            int preset = ShaderTestBlocks.GALLERY.indexOf(key.id().getPath());
            if (key.getVariant().equals("inventory")) {
                String id = preset >= 0 ? "gallery" : key.id().getPath();
                for (TestRenderType layer : layers) {
                    if (layer.id.equals(id)) return new GalleryModel(model, preset, layer.preview);
                }
                return model;
            }
            if (key.id().equals(ShaderTestBlocks.id("jelly"))) return new GalleryModel(model, GalleryModel.JELLY, null);
            if (key.id().equals(ShaderTestBlocks.id("ember"))) return new ConnectedBlockModel(model, 2 / 16f);
            if (key.id().equals(ShaderTestBlocks.id("aurora"))) return new ConnectedBlockModel(model, 0);
            return preset >= 0 ? new GalleryModel(model, preset, null) : model;
        });
    }

    /**
     * registers one chunk layer per test shader.
     * posted while {@link RenderType} initializes, so base layers are only looked up when drawing
     */
    @SubscribeEvent
    public static void layers(RegisterChunkBufferLayersEvent event) {
        if (FMLEnvironment.production) return;
        layers = List.of(
                new TestRenderType("prism", RenderType::solid, false),
                new TestRenderType("ember", RenderType::cutout, false),
                new TestRenderType("jelly", RenderType::solid, false),
                new TestRenderType("rift", RenderType::solid, false),
                new TestRenderType("noise", RenderType::solid, false),
                new TestRenderType("noise_2d", RenderType::solid, false),
                new TestRenderType("noise_volume", RenderType::solid, false),
                new TestRenderType("gallery", RenderType::solid, false),
                // Last, so it blends over the opaque layers.
                new TestRenderType("aurora", RenderType::solid, true)
        );
        layers.forEach(event::register);
    }

    /**
     * exposes the layers to block models via {@code render_type}
     */
    @SubscribeEvent
    public static void namedLayers(RegisterNamedRenderTypesEvent event) {
        for (TestRenderType layer : layers) {
            event.register(ShaderTestBlocks.id(layer.id), layer, layer.translucent
                    ? RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS)
                    : RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
        }
    }

    /**
     * registers the world shader and the item preview shader of each layer
     */
    @SubscribeEvent
    public static void shaders(RegisterShadersEvent event) throws IOException {
        for (TestRenderType layer : layers) {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ShaderTestBlocks.id(layer.id),
                    DefaultVertexFormat.BLOCK), loaded -> layer.shader = loaded);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ShaderTestBlocks.id("item_" + layer.id),
                    DefaultVertexFormat.NEW_ENTITY), loaded -> layer.preview.shader = loaded);
        }
    }

    /**
     * wraps the state of a vanilla layer and swaps its shader for a test shader
     */
    private static final class TestRenderType extends RenderType {
        private final String id;
        private final boolean translucent;
        private final Supplier<RenderType> base;
        private ShaderInstance shader;
        /**
         * the render type drawing the item form, or null if this is one itself
         */
        private final TestRenderType preview;

        private TestRenderType(String id, Supplier<RenderType> base, boolean translucent) {
            this(id, base, translucent, false);
        }

        private TestRenderType(String id, Supplier<RenderType> base, boolean translucent, boolean item) {
            super("kaplib_" + id, item ? DefaultVertexFormat.NEW_ENTITY : DefaultVertexFormat.BLOCK, VertexFormat.Mode.QUADS, 4096, false, translucent, () -> {}, () -> {});
            this.id = id;
            this.base = base;
            preview = item ? null : new TestRenderType("item_" + id, () -> RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS), translucent, true);
            this.translucent = translucent;
        }

        /**
         * sets the given uniform, if the shader declares it
         */
        private void setUniform(String name, float... values) {
            Uniform uniform = shader.getUniform(name);
            if (uniform != null) uniform.set(values);
        }

        @Override
        public void setupRenderState() {
            base.get().setupRenderState();
            RenderSystem.setShader(() -> shader);
            setUniform("SingularityParams",
                    ShaderModuleClientConfig.SINGULARITY_SCALE.get().floatValue(),
                    ShaderModuleClientConfig.SINGULARITY_RATE.get().floatValue(),
                    ShaderModuleClientConfig.SINGULARITY_LENSING.get().floatValue(),
                    ShaderModuleClientConfig.SINGULARITY_DISKTILT.get().floatValue());
            setUniform("TeslaParams",
                    ShaderModuleClientConfig.TESLA_SCALE.get().floatValue(),
                    ShaderModuleClientConfig.TESLA_RATE.get().floatValue(),
                    ShaderModuleClientConfig.TESLA_BRANCHES.get().floatValue(),
                    ShaderModuleClientConfig.TESLA_SPREAD.get().floatValue());
            setUniform("KaleidoscopeParams",
                    ShaderModuleClientConfig.KALEIDOSCOPE_SCALE.get().floatValue(),
                    ShaderModuleClientConfig.KALEIDOSCOPE_RATE.get().floatValue(),
                    ShaderModuleClientConfig.KALEIDOSCOPE_FACETS.get().floatValue(),
                    ShaderModuleClientConfig.KALEIDOSCOPE_TWIST.get().floatValue());
            setUniform("CrystalParams",
                    ShaderModuleClientConfig.CRYSTAL_SCALE.get().floatValue(),
                    ShaderModuleClientConfig.CRYSTAL_RATE.get().floatValue(),
                    ShaderModuleClientConfig.CRYSTAL_REFRACTION.get().floatValue(),
                    ShaderModuleClientConfig.CRYSTAL_THICKNESS.get().floatValue());
            setUniform("WatcherParams",
                    ShaderModuleClientConfig.WATCHER_SCALE.get().floatValue(),
                    ShaderModuleClientConfig.WATCHER_RATE.get().floatValue(),
                    ShaderModuleClientConfig.WATCHER_PUPIL.get().floatValue(),
                    ShaderModuleClientConfig.WATCHER_GAZE.get().floatValue());
            setUniform("GalleryConnections",
                    ShaderModuleClientConfig.CROSS_CONNECT.get() ? 1f : 0f,
                    ShaderModuleClientConfig.BLEND_COLORS.get() ? 1f : 0f);
            setUniform("GalleryEdges",
                    ShaderModuleClientConfig.EDGE_WIDTH.get().floatValue(),
                    ShaderModuleClientConfig.FACE_SHADING.get().floatValue(),
                    ShaderModuleClientConfig.FILTER_PATTERNS.get() ? 1f : 0f);
            setUniform("GalleryOptions",
                    ShaderModuleClientConfig.SPEED.get().floatValue(),
                    ShaderModuleClientConfig.DEFORMATION.get().floatValue());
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
