package net.kapitencraft.kap_lib.shader.mixin.classes.client.vanilla;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class AddChunkPositionUniformNoSodiumMixin {

    @Inject(method = "renderSectionLayer", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;bind()V"))
    private void addChunkPositionUniform(
            RenderType renderType, double x, double y, double z, Matrix4f frustrumMatrix, Matrix4f projectionMatrix, CallbackInfo ci,
            //locals
            @Local ShaderInstance shaderInstance, @Local BlockPos pos
    ) {
        Uniform chunkPosition = shaderInstance.getUniform("ChunkPosition");
        if (chunkPosition != null) {
            chunkPosition.set((float) pos.getX(), pos.getY(), pos.getZ());
            chunkPosition.upload();
        }
    }
}
