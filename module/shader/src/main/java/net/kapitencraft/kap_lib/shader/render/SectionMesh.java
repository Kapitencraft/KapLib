package net.kapitencraft.kap_lib.shader.render;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.RenderType;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

import java.util.IdentityHashMap;
import java.util.Map;

/** Heap-owned until the render thread accepts the section. */
public record SectionMesh(byte[] bytes, MeshData.DrawState state) {
    public static SectionMesh copy(MeshData mesh) {
        var vertices = mesh.vertexBuffer();
        byte[] bytes = new byte[vertices.remaining()];
        vertices.get(bytes);
        return new SectionMesh(bytes, mesh.drawState());
    }

    public static Map<RenderType, VertexBuffer> upload(Map<RenderType, SectionMesh> meshes) {
        var buffers = new IdentityHashMap<RenderType, VertexBuffer>(meshes.size());
        boolean complete = false;
        try {
            for (var entry : meshes.entrySet()) {
                var part = entry.getValue();
                VertexBuffer buffer = entry.getKey().sortOnUpload() ? new SortedBuffer() : new VertexBuffer(VertexBuffer.Usage.STATIC);
                buffers.put(entry.getKey(), buffer);
                try (var staging = new ByteBufferBuilder(part.bytes.length)) {
                    MemoryUtil.memByteBuffer(staging.reserve(part.bytes.length), part.bytes.length).put(part.bytes);
                    var mesh = new MeshData(staging.build(), part.state);
                    buffer.bind();
                    if (buffer instanceof SortedBuffer sorted) sorted.prepare(mesh);
                    buffer.upload(mesh);
                }
            }
            complete = true;
            return buffers;
        } finally {
            VertexBuffer.unbind();
            if (!complete) buffers.values().forEach(VertexBuffer::close);
        }
    }

    static final class SortedBuffer extends VertexBuffer {
        private MeshData.SortState sort;
        private float lastX = Float.POSITIVE_INFINITY;
        private float lastY;
        private float lastZ;

        SortedBuffer() {
            super(Usage.STATIC);
        }

        void prepare(MeshData mesh) {
            // Index storage must outlive upload. Capture centroids directly from the BLOCK quad diagonal.
            var vertices = mesh.vertexBuffer().asFloatBuffer();
            int stride = mesh.drawState().format().getVertexSize() / Float.BYTES;
            var centers = new Vector3f[mesh.drawState().vertexCount() / 4];
            for (int i = 0; i < centers.length; i++) {
                int a = i * 4 * stride;
                int c = a + 2 * stride;
                centers[i] = new Vector3f(vertices.get(a) + vertices.get(c),
                        vertices.get(a + 1) + vertices.get(c + 1), vertices.get(a + 2) + vertices.get(c + 2)).mul(0.5F);
            }
            sort = new MeshData.SortState(centers, mesh.drawState().indexType());
        }

        void resort(float x, float y, float z) {
            float dx = x - lastX, dy = y - lastY, dz = z - lastZ;
            if (dx * dx + dy * dy + dz * dz <= 1) return;
            try (var indices = new ByteBufferBuilder(sort.centroids().length * 6 * sort.indexType().bytes)) {
                uploadIndexBuffer(sort.buildSortedIndexBuffer(indices, VertexSorting.byDistance(x, y, z)));
            }
            lastX = x;
            lastY = y;
            lastZ = z;
        }
    }
}
