package net.kapitencraft.kap_lib.shader.mixin.classes.client.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.DefaultMaterials;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.frapi.mesh.MutableQuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.texture.SpriteFinderCache;
import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.kapitencraft.kap_lib.shader.render.sodium.CustomMeshes;
import net.minecraft.client.renderer.RenderType;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockRenderer.class, remap = false)
public abstract class BlockRendererMixin {
    @Shadow @Final private Vector3f posOffset;
    @Shadow private ChunkBuildBuffers buffers;
    @Unique private RenderType kapLib$layer;

    @WrapOperation(method = "processQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/DefaultMaterials;forRenderLayer(Lnet/minecraft/client/renderer/RenderType;)Lnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;"))
    private Material kapLib$select(RenderType type, Operation<Material> original) {
        kapLib$layer = BlockRenderTypes.isCustom(type) ? type : null;
        return kapLib$layer == null ? original.call(type) : DefaultMaterials.SOLID;
    }

    @Inject(method = "bufferQuad", at = @At("HEAD"), cancellable = true)
    private void kapLib$emit(MutableQuadViewImpl quad, float[] brightness, Material material, CallbackInfo ci) {
        if (kapLib$layer == null) return;
        var builder = CustomMeshes.CURRENT.get().buffer(kapLib$layer);
        var normal = quad.faceNormal();
        for (int i = 0; i < 4; i++) {
            int color = quad.color(i);
            float shade = brightness[i];
            builder.addVertex(quad.x(i) + posOffset.x, quad.y(i) + posOffset.y, quad.z(i) + posOffset.z)
                    .setColor((int) ((color >> 16 & 255) * shade), (int) ((color >> 8 & 255) * shade),
                            (int) ((color & 255) * shade), color >>> 24)
                    .setUv(quad.u(i), quad.v(i)).setLight(quad.lightmap(i));
            if (quad.hasNormal(i)) builder.setNormal(quad.normalX(i), quad.normalY(i), quad.normalZ(i));
            else builder.setNormal(normal.x, normal.y, normal.z);
        }
        var sprite = quad.sprite(SpriteFinderCache.forBlockAtlas());
        if (sprite != null) buffers.get(material).addSprite(sprite);
        ci.cancel();
    }
}
