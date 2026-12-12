package artifacts.item;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import artifacts.common.ArtifactEffects;
import artifacts.common.SlotGroup;
import baubles.api.BaubleType;
import baubles.api.expanded.BaubleItemHelper;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** An artifact worn in a Baubles Expanded slot. Its effects live in {@link ArtifactEffects}. */
public class ItemBaubleArtifact extends ItemArtifact implements IBaubleExpanded {

    public final SlotGroup group;
    /** Sound played when equipped: name, volume, pitch. */
    private final String equipSound;
    private final float equipPitch;

    public ItemBaubleArtifact(String name, SlotGroup group, String equipSound, float equipPitch) {
        super(name);
        this.group = group;
        this.equipSound = equipSound;
        this.equipPitch = equipPitch;
    }

    public ItemBaubleArtifact(String name, SlotGroup group) {
        this(name, group, null, 1);
    }

    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        return new String[] { group.type() };
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return group.legacy;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            ArtifactEffects.onWornTick(this, stack, (EntityPlayer) entity);
        }
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase entity) {
        if (equipSound != null && entity != null && !entity.worldObj.isRemote) {
            entity.worldObj.playSoundAtEntity(entity, equipSound, 0.6F, equipPitch);
        }
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase entity) {}

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return BaubleItemHelper.onBaubleRightClick(stack, world, player);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        BaubleItemHelper.addSlotInformation(tooltip, getBaubleTypes(stack));
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected void addEffectTooltip(List<String> tooltip) {
        String key = getUnlocalizedName() + ".tooltip";
        if (StatCollector.canTranslate(key + ".0")) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(key + ".0"));
            String sprint = net.minecraft.client.settings.GameSettings.getKeyDisplayString(
                net.minecraft.client.Minecraft.getMinecraft().gameSettings.keyBindSprint.getKeyCode());
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(key + ".1", sprint));
        } else {
            super.addEffectTooltip(tooltip);
        }
        if (this == artifacts.common.ModItems.drinkingHatNovelty) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("item.artifacts.plastic_drinking_hat.tooltip"));
        }
    }
}
