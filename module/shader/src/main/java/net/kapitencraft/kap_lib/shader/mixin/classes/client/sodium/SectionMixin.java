package net.kapitencraft.kap_lib.shader.mixin.classes.client.sodium;

import com.mojang.blaze3d.vertex.VertexBuffer;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.kapitencraft.kap_lib.shader.render.sodium.CustomMeshes;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(value = RenderSection.class, remap = false)
public abstract class SectionMixin implements CustomMeshes.Uploaded {
    @Unique private Map<RenderType, VertexBuffer> kapLib$uploaded;

    @Override
    public Map<RenderType, VertexBuffer> kapLib$buffers() {
        return kapLib$uploaded;
    }

    @Inject(method = "setInfo", at = @At("HEAD"))
    private void kapLib$replace(BuiltSectionInfo info, CallbackInfoReturnable<Boolean> ci) {
        CustomMeshes meshes = info == null ? null : ((CustomMeshes.Pending) info).kapLib$take();
        var replacement = meshes == null ? null : meshes.upload();
        kapLib$release();
        kapLib$uploaded = replacement;
    }

    @Inject(method = "delete", at = @At("HEAD"))
    private void kapLib$delete(CallbackInfo ci) {
        kapLib$release();
    }

    @Unique
    private void kapLib$release() {
        if (kapLib$uploaded != null) kapLib$uploaded.values().forEach(VertexBuffer::close);
        kapLib$uploaded = null;
    }
}
