package artifacts.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import artifacts.ModConfig;
import artifacts.common.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Base of every artifact: a single, rare item whose durability comes from the config (0 = unbreakable). */
public class ItemArtifact extends Item {

    public final String name;

    public ItemArtifact(String name) {
        this.name = name;
        setUnlocalizedName("artifacts." + name);
        setTextureName("artifacts:" + name);
        setMaxStackSize(1);
        setCreativeTab(ModItems.TAB);
        Integer d = ModConfig.durability.get(name);
        if (d != null && d > 0) {
            setMaxDamage(d);
        }
    }

    public boolean isCosmetic() {
        return ModConfig.isCosmetic(name);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.rare;
    }

    @Override
    public boolean isRepairable() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (isCosmetic()) {
            tooltip.add(EnumChatFormatting.GRAY + "" + EnumChatFormatting.ITALIC
                + StatCollector.translateToLocal("artifacts.cosmetic.tooltip"));
        } else if (ModConfig.showTooltips) {
            addEffectTooltip(tooltip);
        }
    }

    @SideOnly(Side.CLIENT)
    protected void addEffectTooltip(List<String> tooltip) {
        String key = getUnlocalizedName() + ".tooltip";
        if (StatCollector.canTranslate(key)) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(key));
        }
    }
}
