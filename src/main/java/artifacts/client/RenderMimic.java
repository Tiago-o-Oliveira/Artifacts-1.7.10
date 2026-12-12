package artifacts.client;

import java.util.Calendar;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import artifacts.client.model.ModelMimic;

/** Renders the chest shell (vanilla chest texture) and then the teeth (mimic texture). */
public class RenderMimic extends RenderLiving {

    private static final ResourceLocation TEETH = new ResourceLocation("artifacts", "textures/entity/mimic.png");
    private static final ResourceLocation CHEST = new ResourceLocation("textures/entity/chest/normal.png");
    private static final ResourceLocation CHRISTMAS = new ResourceLocation("textures/entity/chest/christmas.png");

    private final ModelMimic.Teeth teeth = new ModelMimic.Teeth();
    private final boolean christmas;

    public RenderMimic() {
        super(new ModelMimic(), 0.45F);
        Calendar c = Calendar.getInstance();
        christmas = c.get(Calendar.MONTH) + 1 == 12 && c.get(Calendar.DATE) >= 24 && c.get(Calendar.DATE) <= 26;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return christmas ? CHRISTMAS : CHEST;
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float age,
        float headYaw, float headPitch, float scale) {
        super.renderModel(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
        if (entity.isInvisible()) return;
        bindTexture(TEETH);
        teeth.setLivingAnimations(entity, limbSwing, limbSwingAmount, renderPartialTicks);
        teeth.render(entity, limbSwing, limbSwingAmount, age, headYaw, headPitch, scale);
    }

    private float renderPartialTicks;

    @Override
    public void doRender(net.minecraft.entity.EntityLiving entity, double x, double y, double z, float yaw,
        float partialTicks) {
        renderPartialTicks = partialTicks;
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }
}
