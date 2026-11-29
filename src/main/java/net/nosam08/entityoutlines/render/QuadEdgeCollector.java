package net.nosam08.entityoutlines.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Captures quad vertices submitted by entity/block/item renderers, deduplicates shared
 * edges, and emits depth-tested wireframe lines into a line {@link VertexConsumer}.
 */
public final class QuadEdgeCollector implements VertexConsumer {
    private static final float QUANTIZE_SCALE = 4096.0f;
    private static final float MIN_EDGE_LEN_SQ = 1.0e-7f;

    private final VertexConsumer lineConsumer;
    private final int color;
    private final float lineWidth;
    private final Set<EdgeKey> seenEdges = new HashSet<>();

    private final float[][] quadVerts = new float[4][3];
    private int vertCount = 0;

    private final Vector3f tmpA = new Vector3f();
    private final Vector3f tmpB = new Vector3f();
    private final Vector3f tmpC = new Vector3f();
    private final Vector3f tmpD = new Vector3f();

    public QuadEdgeCollector(VertexConsumer lineConsumer, int color, float lineWidth) {
        this.lineConsumer = lineConsumer;
        this.color = color;
        this.lineWidth = lineWidth;
    }

    public void emitBakedQuad(PoseStack.Pose pose, BakedQuad quad) {
        Matrix4fc mat = pose.pose();
        transform(mat, quad.position0(), this.tmpA);
        transform(mat, quad.position1(), this.tmpB);
        transform(mat, quad.position2(), this.tmpC);
        transform(mat, quad.position3(), this.tmpD);
        addEdge(this.tmpA.x, this.tmpA.y, this.tmpA.z, this.tmpB.x, this.tmpB.y, this.tmpB.z);
        addEdge(this.tmpB.x, this.tmpB.y, this.tmpB.z, this.tmpC.x, this.tmpC.y, this.tmpC.z);
        addEdge(this.tmpC.x, this.tmpC.y, this.tmpC.z, this.tmpD.x, this.tmpD.y, this.tmpD.z);
        addEdge(this.tmpD.x, this.tmpD.y, this.tmpD.z, this.tmpA.x, this.tmpA.y, this.tmpA.z);
    }

    public void emitMeshQuad(PoseStack.Pose pose, QuadView quad) {
        for (int vertex = 0; vertex < 4; vertex++) {
            pose.pose().transformPosition(quad.x(vertex), quad.y(vertex), quad.z(vertex), this.tmpA);
            addVertex(this.tmpA.x, this.tmpA.y, this.tmpA.z);
        }
    }

    private static void transform(Matrix4fc mat, Vector3fc src, Vector3f dst) {
        mat.transformPosition(src.x(), src.y(), src.z(), dst);
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        float[] slot = this.quadVerts[this.vertCount++];
        slot[0] = x;
        slot[1] = y;
        slot[2] = z;
        if (this.vertCount == 4) {
            flushQuad();
        }
        return this;
    }

    private void flushQuad() {
        float[] v0 = this.quadVerts[0];
        float[] v1 = this.quadVerts[1];
        float[] v2 = this.quadVerts[2];
        float[] v3 = this.quadVerts[3];
        addEdge(v0[0], v0[1], v0[2], v1[0], v1[1], v1[2]);
        addEdge(v1[0], v1[1], v1[2], v2[0], v2[1], v2[2]);
        addEdge(v2[0], v2[1], v2[2], v3[0], v3[1], v3[2]);
        addEdge(v3[0], v3[1], v3[2], v0[0], v0[1], v0[2]);
        this.vertCount = 0;
    }

    public void flush() {
        if (this.vertCount == 3) {
            float[] v0 = this.quadVerts[0];
            float[] v1 = this.quadVerts[1];
            float[] v2 = this.quadVerts[2];
            addEdge(v0[0], v0[1], v0[2], v1[0], v1[1], v1[2]);
            addEdge(v1[0], v1[1], v1[2], v2[0], v2[1], v2[2]);
            addEdge(v2[0], v2[1], v2[2], v0[0], v0[1], v0[2]);
        }
        this.vertCount = 0;
    }

    private void addEdge(float ax, float ay, float az, float bx, float by, float bz) {
        float dx = bx - ax;
        float dy = by - ay;
        float dz = bz - az;
        float lenSq = dx * dx + dy * dy + dz * dz;
        if (lenSq < MIN_EDGE_LEN_SQ) {
            return;
        }

        EdgeKey key = EdgeKey.of(ax, ay, az, bx, by, bz);
        if (!this.seenEdges.add(key)) {
            return;
        }

        float invLen = 1.0f / (float) Math.sqrt(lenSq);
        float nx = dx * invLen;
        float ny = dy * invLen;
        float nz = dz * invLen;

        this.lineConsumer.addVertex(ax, ay, az)
            .setColor(this.color)
            .setNormal(nx, ny, nz)
            .setLineWidth(this.lineWidth);
        this.lineConsumer.addVertex(bx, by, bz)
            .setColor(this.color)
            .setNormal(nx, ny, nz)
            .setLineWidth(this.lineWidth);
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        return this;
    }

    @Override
    public VertexConsumer setColor(int color) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float nx, float ny, float nz) {
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        return this;
    }

    private record EdgeKey(int ax, int ay, int az, int bx, int by, int bz) {
        static EdgeKey of(float x1, float y1, float z1, float x2, float y2, float z2) {
            int qx1 = Math.round(x1 * QUANTIZE_SCALE);
            int qy1 = Math.round(y1 * QUANTIZE_SCALE);
            int qz1 = Math.round(z1 * QUANTIZE_SCALE);
            int qx2 = Math.round(x2 * QUANTIZE_SCALE);
            int qy2 = Math.round(y2 * QUANTIZE_SCALE);
            int qz2 = Math.round(z2 * QUANTIZE_SCALE);
            if (compare(qx1, qy1, qz1, qx2, qy2, qz2) <= 0) {
                return new EdgeKey(qx1, qy1, qz1, qx2, qy2, qz2);
            }
            return new EdgeKey(qx2, qy2, qz2, qx1, qy1, qz1);
        }

        private static int compare(int x1, int y1, int z1, int x2, int y2, int z2) {
            if (x1 != x2) return Integer.compare(x1, x2);
            if (y1 != y2) return Integer.compare(y1, y2);
            return Integer.compare(z1, z2);
        }
    }
}
