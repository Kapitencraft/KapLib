package net.kapitencraft.kap_lib.shader.mixin.classes.client.vanilla;

import com.mojang.blaze3d.vertex.MeshData;
import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.kapitencraft.kap_lib.shader.render.CompiledLayers;
import net.kapitencraft.kap_lib.shader.render.SectionMesh;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection$RebuildTask")
public abstract class RebuildMixin {
    @Inject(method = "lambda$doTask$0", at = @At("HEAD"), cancellable = true)
    private void kapLib$stage(List<?> uploads, CompiledSection compiled, RenderType type, MeshData mesh, CallbackInfo ci) {
        if (!BlockRenderTypes.isCustom(type)) return;
        try (mesh) {
            ((CompiledLayers) compiled).kapLib$stage(type, SectionMesh.copy(mesh));
            ((CompiledSectionAccessor) compiled).kapLib$layers().add(type);
        }
        ci.cancel();
    }
}
