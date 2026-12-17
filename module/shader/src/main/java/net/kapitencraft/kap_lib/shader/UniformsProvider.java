package net.kapitencraft.kap_lib.shader;

import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;

/**
 * provides the uniforms KapLib adds to every shader declaring them
 */
public class UniformsProvider {

    /**
     * sets the {@code CameraPosition} uniform of the given shader, if it has one
     */
    public static void applyCameraPosition(ShaderInstance inst) {
        Uniform uniform = inst.getUniform("CameraPosition");
        if (uniform == null) return;
        Vec3 camPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        uniform.set((float) camPos.x, (float) camPos.y, (float) camPos.z);
    }
}
