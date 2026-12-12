package artifacts.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import artifacts.item.ItemBaubleArtifact;
import baubles.api.BaublesApi;
import baubles.common.container.InventoryBaubles;

/** Lookups into a player's Baubles Expanded inventory. */
public final class Equipped {

    private Equipped() {}

    public static IInventory inventory(EntityPlayer player) {
        try {
            return BaublesApi.getBaubles(player);
        } catch (Throwable t) {
            return null;
        }
    }

    /** True if the entity is a player wearing the artifact and the artifact isn't cosmetic-only. */
    public static boolean has(Entity entity, ItemBaubleArtifact item) {
        return entity instanceof EntityPlayer && !item.isCosmetic() && find((EntityPlayer) entity, item) != null;
    }

    /** Like {@link #has} but also true for cosmetic artifacts (used for rendering). */
    public static boolean wears(EntityPlayer player, ItemBaubleArtifact item) {
        return find(player, item) != null;
    }

    public static ItemStack find(EntityPlayer player, ItemBaubleArtifact item) {
        IInventory inv = inventory(player);
        if (inv == null) return null;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s != null && s.getItem() == item) return s;
        }
        return null;
    }

    public static void damage(EntityPlayer player, ItemBaubleArtifact item) {
        damage(player, item, 1);
    }

    /** Damages every equipped copy of the artifact, breaking it when it runs out of durability. */
    public static void damage(EntityPlayer player, ItemBaubleArtifact item, int amount) {
        if (player.worldObj.isRemote || player.capabilities.isCreativeMode || item.getMaxDamage() <= 0 || amount <= 0) {
            return;
        }
        IInventory inv = inventory(player);
        if (inv == null) return;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s == null || s.getItem() != item) continue;
            if (s.attemptDamageItem(amount, player.getRNG())) {
                player.renderBrokenItemStack(s);
                inv.setInventorySlotContents(i, null);
            } else {
                // re-set the stack so Baubles syncs the new damage value, without firing equip events
                boolean block = false;
                if (inv instanceof InventoryBaubles) {
                    block = ((InventoryBaubles) inv).blockEvents;
                    ((InventoryBaubles) inv).blockEvents = true;
                }
                inv.setInventorySlotContents(i, s);
                if (inv instanceof InventoryBaubles) ((InventoryBaubles) inv).blockEvents = block;
            }
        }
    }
}
