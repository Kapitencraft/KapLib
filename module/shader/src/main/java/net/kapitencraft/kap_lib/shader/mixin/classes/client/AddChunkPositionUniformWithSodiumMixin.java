package net.kapitencraft.kap_lib.shader.mixin.classes.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import net.caffeinemc.mods.sodium.client.gl.device.CommandList;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.DefaultChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderListIterable;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DefaultChunkRenderer.class)
public class AddChunkPositionUniformWithSodiumMixin {

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/DefaultChunkRenderer;setModelMatrixUniforms(Lnet/caffeinemc/mods/sodium/client/render/chunk/shader/ChunkShaderInterface;Lnet/caffeinemc/mods/sodium/client/render/chunk/region/RenderRegion;Lnet/caffeinemc/mods/sodium/client/render/viewport/CameraTransform;)V"))
    private void addChunkPositionMixin(ChunkRenderMatrices matrices, CommandList commandList,
                                       ChunkRenderListIterable renderLists, TerrainRenderPass renderPass,
                                       CameraTransform camera, boolean indexedRenderingEnabled, CallbackInfo ci,
                                       @Local(name = "region") RenderRegion renderRegion
                                       ) {
        Uniform chunkPosition = RenderSystem.getShader().getUniform("ChunkPosition");
        if (chunkPosition != null) {
            chunkPosition.set(renderRegion.getX(), renderRegion.getY(), renderRegion.getZ());
            chunkPosition.upload();
        }
    }
}
