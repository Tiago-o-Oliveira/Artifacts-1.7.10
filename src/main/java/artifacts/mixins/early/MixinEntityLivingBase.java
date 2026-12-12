package artifacts.mixins.early;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import artifacts.common.Movement;

/**
 * Helium Flamingo makes the player use water physics in the air; Charm of Sinking makes the player use land physics
 * in water (1.16 did both through Expandability's PlayerSwimEvent).
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase {

    @Redirect(method = "moveEntityWithHeading",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isInWater()Z"))
    private boolean artifacts$waterPhysics(EntityLivingBase self) {
        Boolean override = Movement.waterOverride(self);
        return override != null ? override : self.isInWater();
    }

    @Redirect(method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isInWater()Z"))
    private boolean artifacts$waterJump(EntityLivingBase self) {
        Boolean override = Movement.waterOverride(self);
        return override != null ? override : self.isInWater();
    }
}
