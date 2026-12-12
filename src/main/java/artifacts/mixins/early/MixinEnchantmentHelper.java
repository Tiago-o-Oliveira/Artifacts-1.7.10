package artifacts.mixins.early;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import artifacts.ModConfig;
import artifacts.common.Equipped;
import artifacts.common.ModItems;

/** Superstitious Hat (looting) and Lucky Scarf (fortune). */
@Mixin(EnchantmentHelper.class)
public abstract class MixinEnchantmentHelper {

    @Inject(method = "getLootingModifier", at = @At("RETURN"), cancellable = true)
    private static void artifacts$looting(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        if (ModItems.superstitiousHat != null && Equipped.has(entity, ModItems.superstitiousHat)) {
            cir.setReturnValue(cir.getReturnValue() + ModConfig.superstitiousLootingBonus);
        }
    }

    @Inject(method = "getFortuneModifier", at = @At("RETURN"), cancellable = true)
    private static void artifacts$fortune(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        if (ModItems.luckyScarf != null && Equipped.has(entity, ModItems.luckyScarf)) {
            cir.setReturnValue(cir.getReturnValue() + ModConfig.luckyScarfFortuneBonus);
        }
    }
}
