package artifacts.mixins.early;

import java.util.Random;

import net.minecraft.inventory.IInventory;
import net.minecraft.util.WeightedRandomChestContent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import artifacts.loot.ArtifactLoot;

@Mixin(WeightedRandomChestContent.class)
public abstract class MixinWeightedRandomChestContent {

    @Inject(method = "generateChestContents", at = @At("TAIL"))
    private static void artifacts$injectArtifacts(Random rand, WeightedRandomChestContent[] items, IInventory inventory,
        int count, CallbackInfo ci) {
        ArtifactLoot.afterGenerate(items, inventory, rand);
    }
}
