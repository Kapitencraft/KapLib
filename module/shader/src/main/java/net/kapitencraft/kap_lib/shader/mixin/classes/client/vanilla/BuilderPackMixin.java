package net.kapitencraft.kap_lib.shader.mixin.classes.client.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(SectionBufferBuilderPack.class)
public abstract class BuilderPackMixin {
    @Shadow @Final private Map<RenderType, ByteBufferBuilder> buffers;

    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;chunkBufferLayers()Ljava/util/List;"))
    private static List<RenderType> kapLib$initialLayers(List<RenderType> layers) {
        return BlockRenderTypes.nativeLayers(layers);
    }

    @Inject(method = "buffer", at = @At("RETURN"), cancellable = true)
    private void kapLib$allocate(RenderType type, CallbackInfoReturnable<ByteBufferBuilder> ci) {
        if (ci.getReturnValue() == null && BlockRenderTypes.isCustom(type)) {
            // Each pack is exclusively borrowed by one compiler. Vanilla clears and closes all map values.
            var builder = new ByteBufferBuilder(Math.min(type.bufferSize(), 4096));
            buffers.put(type, builder);
            ci.setReturnValue(builder);
        }
    }
}
