package net.kapitencraft.kap_lib.shader.mixin.classes.client;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderType.class)
public class RenderTypeMixin {

    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableList;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableList;"))
    private static ImmutableList<Object> addRenderTypes(Object e1, Object e2, Object e3, Object e4, Object e5, Operation<ImmutableList<Object>> original) {
        ImmutableList<Object> base = original.call(e1, e2, e3, e4, e5);
        BlockRenderTypes.register(base);
        if (BlockRenderTypes.RENDER_TYPES.isEmpty()) return base;
        return ImmutableList.builder().addAll(base).addAll(BlockRenderTypes.RENDER_TYPES).build();
    }
}
