package net.kapitencraft.kap_lib.shader.render.sodium;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.kapitencraft.kap_lib.shader.render.SectionMesh;
import net.minecraft.client.renderer.RenderType;

import java.util.IdentityHashMap;
import java.util.Map;

public final class CustomMeshes implements AutoCloseable {
    public interface Pending {
        void kapLib$set(CustomMeshes meshes);
        CustomMeshes kapLib$take();
    }

    public interface Uploaded {
        Map<RenderType, VertexBuffer> kapLib$buffers();
    }

    public static final ThreadLocal<CustomMeshes> CURRENT = new ThreadLocal<>();
    private final Map<RenderType, Part> parts = new IdentityHashMap<>();

    public BufferBuilder buffer(RenderType type) {
        return parts.computeIfAbsent(type, ignored -> new Part()).builder;
    }

    public boolean finish() {
        var iterator = parts.values().iterator();
        while (iterator.hasNext()) {
            Part part = iterator.next();
            // Rejected outputs are GC-only. Never transfer a worker's native allocator.
            try (MeshData mesh = part.builder.build()) {
                if (mesh == null) {
                    part.storage.close();
                    iterator.remove();
                    continue;
                }
                part.mesh = SectionMesh.copy(mesh);
            }
        }
        return !parts.isEmpty();
    }

    public Map<RenderType, VertexBuffer> upload() {
        var meshes = new IdentityHashMap<RenderType, SectionMesh>(parts.size());
        parts.forEach((type, part) -> meshes.put(type, part.mesh));
        return SectionMesh.upload(meshes);
    }

    @Override
    public void close() {
        for (Part part : parts.values()) part.storage.close();
    }

    private static final class Part {
        final ByteBufferBuilder storage = new ByteBufferBuilder(4096);
        final BufferBuilder builder = new BufferBuilder(storage, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        SectionMesh mesh;
    }
}
