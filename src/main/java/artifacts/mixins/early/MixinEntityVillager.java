package artifacts.mixins.early;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import artifacts.ModConfig;
import artifacts.common.Equipped;
import artifacts.common.ModItems;

/**
 * Villager Hat: lower emerald prices. Players wearing the hat see discounted copies of the trades; using a copy is
 * redirected to the original trade so trade uses and unlocking work as usual.
 */
@Mixin(EntityVillager.class)
public abstract class MixinEntityVillager {

    @Unique
    private final Map<MerchantRecipe, MerchantRecipe> artifacts$originals = new WeakHashMap<>();

    @Inject(method = "getRecipes", at = @At("RETURN"), cancellable = true)
    private void artifacts$discount(EntityPlayer player, CallbackInfoReturnable<MerchantRecipeList> cir) {
        MerchantRecipeList list = cir.getReturnValue();
        if (list == null || player == null || player.worldObj.isRemote || ModConfig.villagerHatDiscount <= 0
            || !Equipped.has(player, ModItems.villagerHat)) {
            return;
        }
        MerchantRecipeList copy = new MerchantRecipeList();
        for (Object o : list) {
            MerchantRecipe original = (MerchantRecipe) o;
            MerchantRecipe recipe = new MerchantRecipe(original.writeToTags());
            artifacts$discount(recipe.getItemToBuy());
            if (recipe.hasSecondItemToBuy()) artifacts$discount(recipe.getSecondItemToBuy());
            artifacts$originals.put(recipe, original);
            copy.add(recipe);
        }
        cir.setReturnValue(copy);
    }

    @Unique
    private static void artifacts$discount(ItemStack stack) {
        if (stack == null || stack.getItem() != Items.emerald || stack.stackSize <= 1) return;
        int off = (int) Math.ceil(stack.stackSize * ModConfig.villagerHatDiscount);
        stack.stackSize = Math.max(1, stack.stackSize - off);
    }

    @ModifyVariable(method = "useRecipe", at = @At("HEAD"), argsOnly = true)
    private MerchantRecipe artifacts$useOriginal(MerchantRecipe recipe) {
        MerchantRecipe original = artifacts$originals.get(recipe);
        if (original == null) return recipe;
        EntityPlayer customer = ((EntityVillager) (Object) this).getCustomer();
        if (customer != null) Equipped.damage(customer, ModItems.villagerHat);
        return original;
    }
}
