package artifacts.client;

import java.nio.FloatBuffer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/**
 * The open umbrella held in hand (1.16 umbrella_idle_in_hand.json: a pole and four tilted canopy panels). In the
 * inventory and on the ground the flat umbrella_in_inventory icon is used.
 */
public class UmbrellaRenderer implements IItemRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("artifacts",
        "textures/items/umbrella_in_hand.png");

    /** Direction from the hand along the arm, in third person item space (see RenderPlayer.renderEquippedItems). */
    private static final FloatBuffer THIRD_PERSON = basis(0.696F, 0.174F, -0.696F);
    private static final FloatBuffer FIRST_PERSON = basis(0, 1, 0);

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    /** Rotation taking model +Y onto the given direction. */
    private static FloatBuffer basis(float dx, float dy, float dz) {
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float[] y = { dx / len, dy / len, dz / len };
        float[] ref = Math.abs(y[2]) < 0.9F ? new float[] { 0, 0, 1 } : new float[] { 1, 0, 0 };
        float[] x = norm(cross(y, ref));
        float[] z = cross(x, y);
        FloatBuffer buf = BufferUtils.createFloatBuffer(16);
        buf.put(new float[] { x[0], x[1], x[2], 0, y[0], y[1], y[2], 0, z[0], z[1], z[2], 0, 0, 0, 0, 1 });
        buf.flip();
        return buf;
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[] { a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0] };
    }

    private static float[] norm(float[] a) {
        float l = (float) Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        return new float[] { a[0] / l, a[1] / l, a[2] / l };
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
        GL11.glPushMatrix();
        boolean first = type == ItemRenderType.EQUIPPED_FIRST_PERSON;
        if (first) GL11.glTranslatef(0.3F, 0.1F, 0.1F);
        FloatBuffer b = first ? FIRST_PERSON : THIRD_PERSON;
        b.rewind();
        GL11.glMultMatrix(b);
        float scale = first ? 1 / 16F : 0.1F;
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(-8, -2, -8);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        drawModel();
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    private static void drawModel() {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        // pole
        cuboid(t, 7, -7, 7, 9, 25, 9, new float[][] { { 1.5F, 0, 2, 8 }, { 0.5F, 0, 1, 8 }, { 0, 0, 0.5F, 8 },
            { 1, 0, 1.5F, 8 }, { 2, 0, 2.5F, 0.5F }, { 2.5F, 0, 3, 0.5F } });
        t.draw();
        // canopy panels, each tilted 22.5 degrees around an edge through (8, 24, 8)
        panel(t, -8, 24, 8, 24, 24.01F, 24, 'x', 22.5F, new float[] { 0, 12, 8, 16 }, new float[] { 0, 8, 8, 12 });
        panel(t, 8, 24, -8, 24, 24.01F, 24, 'z', -22.5F, new float[] { 12, 8, 16, 16 }, new float[] { 12, 8, 16, 16 });
        panel(t, -8, 24, -8, 8, 24.01F, 24, 'z', 22.5F, new float[] { 8, 8, 12, 16 }, new float[] { 8, 8, 12, 16 });
        panel(t, -8, 24, -8, 24, 24.01F, 8, 'x', -22.5F, new float[] { 0, 8, 8, 12 }, new float[] { 0, 12, 8, 16 });
    }

    private static void panel(Tessellator t, float x1, float y1, float z1, float x2, float y2, float z2, char axis,
        float angle, float[] up, float[] down) {
        GL11.glPushMatrix();
        GL11.glTranslatef(8, 24, 8);
        GL11.glRotatef(angle, axis == 'x' ? 1 : 0, 0, axis == 'z' ? 1 : 0);
        GL11.glTranslatef(-8, -24, -8);
        t.startDrawingQuads();
        // up
        quad(t, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, up, 0, 1, 0);
        // down
        quad(t, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, down, 0, -1, 0);
        t.draw();
        GL11.glPopMatrix();
    }

    /** Faces in order north, south, west, east, up, down; UVs in 0..16 units like block models. */
    private static void cuboid(Tessellator t, float x1, float y1, float z1, float x2, float y2, float z2,
        float[][] uv) {
        quad(t, x2, y2, z1, x1, y2, z1, x1, y1, z1, x2, y1, z1, uv[0], 0, 0, -1);
        quad(t, x1, y2, z2, x2, y2, z2, x2, y1, z2, x1, y1, z2, uv[1], 0, 0, 1);
        quad(t, x1, y2, z1, x1, y2, z2, x1, y1, z2, x1, y1, z1, uv[2], -1, 0, 0);
        quad(t, x2, y2, z2, x2, y2, z1, x2, y1, z1, x2, y1, z2, uv[3], 1, 0, 0);
        quad(t, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2, uv[4], 0, 1, 0);
        quad(t, x1, y1, z2, x2, y1, z2, x2, y1, z1, x1, y1, z1, uv[5], 0, -1, 0);
    }

    /** Corners top-left, top-right, bottom-right, bottom-left as seen from outside. */
    private static void quad(Tessellator t, float ax, float ay, float az, float bx, float by, float bz, float cx,
        float cy, float cz, float dx, float dy, float dz, float[] uv, float nx, float ny, float nz) {
        float u0 = uv[0] / 16, v0 = uv[1] / 16, u1 = uv[2] / 16, v1 = uv[3] / 16;
        t.setNormal(nx, ny, nz);
        t.addVertexWithUV(ax, ay, az, u0, v0);
        t.addVertexWithUV(dx, dy, dz, u0, v1);
        t.addVertexWithUV(cx, cy, cz, u1, v1);
        t.addVertexWithUV(bx, by, bz, u1, v0);
    }
}
