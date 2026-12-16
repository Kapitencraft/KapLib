package net.kapitencraft.kap_lib.shader.render;

import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.renderer.RenderType;

import java.util.Map;

public interface CompiledLayers {
    void kapLib$stage(RenderType type, SectionMesh mesh);
    Map<RenderType, VertexBuffer> kapLib$upload();
    void kapLib$release();
}
