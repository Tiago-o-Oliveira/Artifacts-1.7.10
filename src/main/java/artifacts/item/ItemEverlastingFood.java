package artifacts.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import artifacts.ModConfig;
import artifacts.common.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Everlasting Beef / Eternal Steak: food that isn't used up, with a cooldown shown as the durability bar. */
public class ItemEverlastingFood extends ItemFood {

    private static final String COOLDOWN_END = "ArtifactsCooldownEnd";
    private static final String COOLDOWN_LENGTH = "ArtifactsCooldownLength";

    public final String name;

    public ItemEverlastingFood(String name, int hunger, float saturation) {
        super(hunger, saturation, false);
        this.name = name;
        setUnlocalizedName("artifacts." + name);
        setTextureName("artifacts:" + name);
        setMaxStackSize(1);
        setCreativeTab(ModItems.TAB);
    }

    private boolean isCosmetic() {
        return ModConfig.isCosmetic(name);
    }

    private static long cooldownEnd(ItemStack stack) {
        return stack.stackTagCompound == null ? 0 : stack.stackTagCompound.getLong(COOLDOWN_END);
    }

    private static boolean onCooldown(ItemStack stack, World world) {
        return world != null && cooldownEnd(stack) > world.getTotalWorldTime();
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (isCosmetic() || onCooldown(stack, world)) return stack;
        return super.onItemRightClick(stack, world, player);
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (isCosmetic()) return stack;
        player.getFoodStats().func_151686_a(this, stack);
        world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
        onFoodEaten(stack, world, player);
        if (!world.isRemote && ModConfig.everlastingCooldown > 0) {
            if (stack.stackTagCompound == null) stack.stackTagCompound = new NBTTagCompound();
            stack.stackTagCompound.setLong(COOLDOWN_END, world.getTotalWorldTime() + ModConfig.everlastingCooldown);
            stack.stackTagCompound.setInteger(COOLDOWN_LENGTH, ModConfig.everlastingCooldown);
        }
        return stack;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return isCosmetic() ? 72000 : ModConfig.everlastingUseDuration;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return onCooldown(stack, clientWorld());
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        World world = clientWorld();
        if (world == null || stack.stackTagCompound == null) return 0;
        int length = Math.max(1, stack.stackTagCompound.getInteger(COOLDOWN_LENGTH));
        long left = cooldownEnd(stack) - world.getTotalWorldTime();
        return Math.max(0, Math.min(1, left / (double) length));
    }

    private static World clientWorld() {
        return artifacts.Artifacts.proxy.clientWorld();
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.rare;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (isCosmetic()) {
            tooltip.add(EnumChatFormatting.GRAY + "" + EnumChatFormatting.ITALIC
                + StatCollector.translateToLocal("artifacts.cosmetic.tooltip"));
        } else if (ModConfig.showTooltips) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(getUnlocalizedName() + ".tooltip"));
        }
    }
}
