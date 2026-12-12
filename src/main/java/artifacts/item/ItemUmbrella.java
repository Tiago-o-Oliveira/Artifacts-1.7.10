package artifacts.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import artifacts.ModConfig;

/** Umbrella: slow falling while held upright, blocks like a sword when used. */
public class ItemUmbrella extends ItemArtifact {

    public ItemUmbrella() {
        super("umbrella");
        setTextureName("artifacts:umbrella_in_inventory");
        setFull3D();
    }

    private boolean isShield() {
        return !isCosmetic() && ModConfig.umbrellaIsShield;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return isShield() ? EnumAction.block : EnumAction.none;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (isShield()) player.setItemInUse(stack, getMaxItemUseDuration(stack));
        return stack;
    }
}
