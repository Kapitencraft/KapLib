package net.kapitencraft.kap_lib.shader.mixin.classes.client.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.kapitencraft.kap_lib.shader.render.CompiledLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Mixin(RenderSection.class)
public abstract class SectionMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;chunkBufferLayers()Ljava/util/List;"))
    private List<RenderType> kapLib$nativeLayers(List<RenderType> layers) {
        return BlockRenderTypes.nativeLayers(layers);
    }

    @WrapOperation(method = {"reset", "setCompiled"}, at = @At(value = "INVOKE", target = "Ljava/util/concurrent/atomic/AtomicReference;set(Ljava/lang/Object;)V"))
    private void kapLib$replace(AtomicReference<CompiledSection> current, Object next, Operation<Void> original) {
        if (BlockRenderTypes.RENDER_TYPES.isEmpty()) {
            original.call(current, next);
            return;
        }
        CompiledSection old = current.getAndSet((CompiledSection) next);
        if (old != CompiledSection.UNCOMPILED && old != CompiledSection.EMPTY && old != next) {
            Minecraft.getInstance().execute(((CompiledLayers) old)::kapLib$release);
        }
    }
}
