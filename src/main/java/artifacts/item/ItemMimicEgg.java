package artifacts.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import artifacts.common.ModItems;
import artifacts.entity.EntityMimic;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Mimic spawn egg (mod entities can't use the vanilla egg in 1.7.10). */
public class ItemMimicEgg extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon overlay;

    public ItemMimicEgg() {
        setUnlocalizedName("artifacts.mimic_spawn_egg");
        setTextureName("spawn_egg");
        setCreativeTab(ModItems.TAB);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        x += Facing.offsetsXForSide[side];
        y += Facing.offsetsYForSide[side];
        z += Facing.offsetsZForSide[side];
        EntityMimic mimic = new EntityMimic(world);
        mimic.setLocationAndAngles(x + 0.5, y, z + 0.5, 0, 0);
        mimic.setFacing(MathHelper.floor_double(player.rotationYaw / 90 + 2.5) & 3);
        if (stack.hasDisplayName()) mimic.setCustomNameTag(stack.getDisplayName());
        world.spawnEntityInWorld(mimic);
        if (!player.capabilities.isCreativeMode) stack.stackSize--;
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass == 0 ? 0x805113 : 0x212121;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon("spawn_egg");
        overlay = register.registerIcon("spawn_egg_overlay");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return pass > 0 ? overlay : itemIcon;
    }
}
