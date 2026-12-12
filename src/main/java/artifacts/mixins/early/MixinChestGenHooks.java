package artifacts.mixins.early;

import java.util.Random;

import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import artifacts.loot.ArtifactLoot;

/** Remembers which category produced an item array, so the container it fills can get artifacts. */
@Mixin(value = ChestGenHooks.class, remap = false)
public abstract class MixinChestGenHooks {

    @Shadow
    private String category;

    @Inject(method = "getItems(Ljava/util/Random;)[Lnet/minecraft/util/WeightedRandomChestContent;", at = @At("RETURN"))
    private void artifacts$recordCategory(Random rnd, CallbackInfoReturnable<WeightedRandomChestContent[]> cir) {
        ArtifactLoot.recordItems(cir.getReturnValue(), this.category);
    }
}
