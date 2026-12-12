package artifacts.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.lwjgl.opengl.GL11;

import artifacts.entity.EntityMimic;

/** The mimic's teeth (1.16 MimicModel) and the chest around them (MimicChestLayerModel, vanilla chest UVs). */
public class ModelMimic extends ModelBase {

    /** Teeth and mouth, textured with artifacts:textures/entity/mimic.png (64x32). */
    public static class Teeth extends ModelBase {

        final ModelRenderer upperTeeth, lowerTeeth, upperMouthOverlay, lowerMouthOverlay;

        public Teeth() {
            textureWidth = 64;
            textureHeight = 32;
            upperTeeth = new ModelRenderer(this, 0, 0);
            lowerTeeth = new ModelRenderer(this, 0, 15);
            upperMouthOverlay = new ModelRenderer(this, 24, 0);
            lowerMouthOverlay = new ModelRenderer(this, 36, 15);
            upperTeeth.addBox(-6, 0, -13, 12, 3, 12);
            lowerTeeth.addBox(-6, -4, -13, 12, 3, 12);
            upperMouthOverlay.addBox(-6, 0, -13, 12, 0, 12, 0.02F);
            lowerMouthOverlay.addBox(-6, -1, -13, 12, 0, 12, 0.02F);
            upperTeeth.setRotationPoint(0, 15, 7);
            lowerTeeth.setRotationPoint(0, 15, 7);
            upperMouthOverlay.setRotationPoint(0, 15, 7);
            lowerMouthOverlay.setRotationPoint(0, 15, 7);
        }

        @Override
        public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
            float partialTicks) {
            float[] a = angles((EntityMimic) entity, partialTicks);
            upperTeeth.rotateAngleX = upperMouthOverlay.rotateAngleX = a[0];
            lowerTeeth.rotateAngleX = lowerMouthOverlay.rotateAngleX = a[1];
        }

        @Override
        public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
            upperTeeth.render(scale);
            lowerTeeth.render(scale);
            upperMouthOverlay.render(scale);
            lowerMouthOverlay.render(scale);
        }
    }

    /** Opening angles of the upper (lid) and lower (bottom) halves. */
    static float[] angles(EntityMimic mimic, float partialTicks) {
        int air = mimic.getTicksInAir();
        if (air <= 0) return new float[] { 0, 0 };
        float t = air - 1 + partialTicks;
        return new float[] { Math.max(-60, t * -6) * 0.0174533F, Math.min(30, t * 3) * 0.0174533F };
    }

    final ModelRenderer lid, bottom, latch;

    /**
     * The chest shell: the 1.7.10 ModelChest boxes (so the vanilla chest texture fits), with the bottom hinged at the
     * back edge like the lid. Rendered shifted by (-8, +8, -8) pixels, which puts the hinge where the 1.16 model has
     * it and the latch on the mimic's front.
     */
    public ModelMimic() {
        textureWidth = 64;
        textureHeight = 64;
        lid = new ModelRenderer(this, 0, 0);
        lid.addBox(0, -5, -14, 14, 5, 14);
        lid.setRotationPoint(1, 7, 15);
        latch = new ModelRenderer(this, 0, 0);
        latch.addBox(-1, -2, -15, 2, 4, 1);
        latch.setRotationPoint(8, 7, 15);
        bottom = new ModelRenderer(this, 0, 19);
        bottom.addBox(0, -1, -14, 14, 10, 14);
        bottom.setRotationPoint(1, 7, 15);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
        float partialTicks) {
        float[] a = angles((EntityMimic) entity, partialTicks);
        lid.rotateAngleX = latch.rotateAngleX = a[0];
        bottom.rotateAngleX = a[1];
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, 0.5F, -0.5F);
        lid.render(scale);
        latch.render(scale);
        bottom.render(scale);
        GL11.glPopMatrix();
    }
}
