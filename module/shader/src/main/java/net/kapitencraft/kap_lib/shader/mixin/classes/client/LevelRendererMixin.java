package net.kapitencraft.kap_lib.shader.mixin.classes.client;

import net.kapitencraft.kap_lib.shader.BlockRenderTypes;
import net.kapitencraft.kap_lib.shader.render.LayerLists;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow private int ticks;
    @Unique private LayerLists kapLib$lists;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderSectionLayer(Lnet/minecraft/client/renderer/RenderType;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V", ordinal = 2, shift = At.Shift.AFTER))
    private void renderChunkLayerExtensions(DeltaTracker delta, boolean outline, Camera camera, GameRenderer game,
                                            LightTexture light, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
        if (BlockRenderTypes.RENDER_TYPES.isEmpty()) return;
        if (kapLib$lists == null) kapLib$lists = new LayerLists();
        var pos = camera.getPosition();
        kapLib$lists.render((LevelRenderer) (Object) this, ticks, pos.x, pos.y, pos.z, view, projection);
    }
}
