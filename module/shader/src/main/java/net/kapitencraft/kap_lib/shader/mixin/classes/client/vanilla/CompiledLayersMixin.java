package net.kapitencraft.kap_lib.shader.mixin.classes.client.vanilla;

import com.mojang.blaze3d.vertex.VertexBuffer;
import net.kapitencraft.kap_lib.shader.render.CompiledLayers;
import net.kapitencraft.kap_lib.shader.render.SectionMesh;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.CompiledSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.IdentityHashMap;
import java.util.Map;

@Mixin(CompiledSection.class)
public abstract class CompiledLayersMixin implements CompiledLayers {
    @Unique private Map<RenderType, SectionMesh> kapLib$pending;
    @Unique private Map<RenderType, VertexBuffer> kapLib$buffers;

    @Override
    public void kapLib$stage(RenderType type, SectionMesh mesh) {
        if (kapLib$pending == null) kapLib$pending = new IdentityHashMap<>(2);
        kapLib$pending.put(type, mesh);
    }

    @Override
    public Map<RenderType, VertexBuffer> kapLib$upload() {
        if (kapLib$pending != null) {
            kapLib$buffers = SectionMesh.upload(kapLib$pending);
            kapLib$pending = null;
        }
        return kapLib$buffers;
    }

    @Override
    public void kapLib$release() {
        if (kapLib$buffers != null) kapLib$buffers.values().forEach(VertexBuffer::close);
        kapLib$buffers = null;
        kapLib$pending = null;
    }
}
