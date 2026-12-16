package net.kapitencraft.kap_lib.shader.mixin.classes.client.sodium;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildContext;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.ChunkBuildOutput;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting.TranslucentGeometryCollector;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.kapitencraft.kap_lib.shader.render.sodium.CustomMeshes;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChunkBuilderMeshingTask.class, remap = false)
public abstract class MeshingMixin {
    // Sodium's mesh appender requests a VertexConsumer directly, bypassing BlockRenderer.
    @Inject(method = "lambda$execute$0", at = @At("HEAD"), cancellable = true)
    private static void kapLib$appender(ChunkBuildBuffers buffers, TranslucentGeometryCollector collector,
                                        RenderType type, CallbackInfoReturnable<VertexConsumer> ci) {
        if (BlockRenderTypes.isCustom(type)) ci.setReturnValue(CustomMeshes.CURRENT.get().buffer(type));
    }

    @WrapMethod(method = "execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;")
    private ChunkBuildOutput kapLib$build(ChunkBuildContext context, CancellationToken token, Operation<ChunkBuildOutput> original) {
        if (BlockRenderTypes.RENDER_TYPES.isEmpty()) return original.call(context, token);
        try (var meshes = new CustomMeshes()) {
            CustomMeshes.CURRENT.set(meshes);
            return original.call(context, token);
        } finally {
            CustomMeshes.CURRENT.remove();
        }
    }

    @WrapOperation(method = "execute", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/data/BuiltSectionInfo$Builder;build()Lnet/caffeinemc/mods/sodium/client/render/chunk/data/BuiltSectionInfo;"))
    private BuiltSectionInfo kapLib$finish(BuiltSectionInfo.Builder builder, Operation<BuiltSectionInfo> original) {
        if (BlockRenderTypes.RENDER_TYPES.isEmpty()) return original.call(builder);
        CustomMeshes meshes = CustomMeshes.CURRENT.get();
        if (!meshes.finish()) return original.call(builder);
        // BuiltSectionInfo uses pass presence only for the geometry visibility bit.
        builder.addRenderPass(DefaultTerrainRenderPasses.SOLID);
        BuiltSectionInfo info = original.call(builder);
        ((CustomMeshes.Pending) info).kapLib$set(meshes);
        return info;
    }
}
