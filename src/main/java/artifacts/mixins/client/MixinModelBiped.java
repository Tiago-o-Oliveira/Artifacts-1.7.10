package artifacts.mixins.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import artifacts.common.Movement;

/** Holding an umbrella upright raises the arm over the head (1.16's THROW_SPEAR pose). */
@Mixin(ModelBiped.class)
public abstract class MixinModelBiped {

    @Shadow
    public ModelRenderer bipedRightArm;

    @Inject(method = "setRotationAngles", at = @At("TAIL"))
    private void artifacts$umbrellaPose(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw,
        float headPitch, float scale, Entity entity, CallbackInfo ci) {
        if (entity instanceof EntityLivingBase && Movement.isHoldingUmbrellaUpright((EntityLivingBase) entity)) {
            bipedRightArm.rotateAngleX = bipedRightArm.rotateAngleX * 0.5F - (float) Math.PI;
            bipedRightArm.rotateAngleY = 0;
        }
    }
}
