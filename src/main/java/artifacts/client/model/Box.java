package artifacts.client.model;

import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.client.renderer.Tessellator;

/** A model box with a separate inflation per axis (1.16 ModelRenderer.addBox with three deltas). */
public class Box extends ModelBox {

    private final TexturedQuad[] quads = new TexturedQuad[6];

    public Box(ModelRenderer r, int u, int v, float x, float y, float z, int w, int h, int d, float gx, float gy,
        float gz) {
        super(r, u, v, x, y, z, w, h, d, 0);
        float x2 = x + w + gx, y2 = y + h + gy, z2 = z + d + gz;
        x -= gx;
        y -= gy;
        z -= gz;
        if (r.mirror) {
            float t = x2;
            x2 = x;
            x = t;
        }
        PositionTextureVertex v7 = new PositionTextureVertex(x, y, z, 0, 0);
        PositionTextureVertex v0 = new PositionTextureVertex(x2, y, z, 0, 8);
        PositionTextureVertex v1 = new PositionTextureVertex(x2, y2, z, 8, 8);
        PositionTextureVertex v2 = new PositionTextureVertex(x, y2, z, 8, 0);
        PositionTextureVertex v3 = new PositionTextureVertex(x, y, z2, 0, 0);
        PositionTextureVertex v4 = new PositionTextureVertex(x2, y, z2, 0, 8);
        PositionTextureVertex v5 = new PositionTextureVertex(x2, y2, z2, 8, 8);
        PositionTextureVertex v6 = new PositionTextureVertex(x, y2, z2, 8, 0);
        float tw = r.textureWidth, th = r.textureHeight;
        quads[0] = new TexturedQuad(new PositionTextureVertex[] { v4, v0, v1, v5 }, u + d + w, v + d, u + d + w + d,
            v + d + h, tw, th);
        quads[1] = new TexturedQuad(new PositionTextureVertex[] { v7, v3, v6, v2 }, u, v + d, u + d, v + d + h, tw, th);
        quads[2] = new TexturedQuad(new PositionTextureVertex[] { v4, v3, v7, v0 }, u + d, v, u + d + w, v + d, tw, th);
        quads[3] = new TexturedQuad(new PositionTextureVertex[] { v1, v2, v6, v5 }, u + d + w, v + d, u + d + w + w, v,
            tw, th);
        quads[4] = new TexturedQuad(new PositionTextureVertex[] { v0, v7, v2, v1 }, u + d, v + d, u + d + w, v + d + h,
            tw, th);
        quads[5] = new TexturedQuad(new PositionTextureVertex[] { v3, v4, v5, v6 }, u + d + w + d, v + d,
            u + d + w + d + w, v + d + h, tw, th);
        if (r.mirror) for (TexturedQuad q : quads) q.flipFace();
    }

    @Override
    public void render(Tessellator tessellator, float scale) {
        for (TexturedQuad q : quads) q.draw(tessellator, scale);
    }

    /** Adds a box with per-axis inflation to a model part. */
    public static void add(ModelRenderer r, int u, int v, float x, float y, float z, int w, int h, int d, float gx,
        float gy, float gz) {
        r.cubeList.add(new Box(r, u, v, x, y, z, w, h, d, gx, gy, gz));
    }
}
