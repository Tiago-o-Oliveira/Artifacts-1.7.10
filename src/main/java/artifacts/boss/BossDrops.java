package artifacts.boss;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import artifacts.item.ItemBaubleArtifact;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Boss artifacts from every supported mod: each boss (by class name, so no mod is needed at compile time) drops its
 * artifact when a player kills it.
 */
public final class BossDrops {

    public static final BossDrops INSTANCE = new BossDrops();

    private static final class Drop {

        final ItemBaubleArtifact item;
        final DoubleSupplier chance;
        final BooleanSupplier fakePlayers;

        Drop(ItemBaubleArtifact item, DoubleSupplier chance, BooleanSupplier fakePlayers) {
            this.item = item;
            this.chance = chance;
            this.fakePlayers = fakePlayers;
        }
    }

    private static final Map<String, Drop> DROPS = new HashMap<>();

    private BossDrops() {}

    public static void register(String bossClass, ItemBaubleArtifact item, DoubleSupplier chance,
        BooleanSupplier fakePlayers) {
        DROPS.put(bossClass, new Drop(item, chance, fakePlayers));
    }

    public static boolean any() {
        return !DROPS.isEmpty();
    }

    public static boolean isBossArtifact(ItemBaubleArtifact item) {
        for (Drop d : DROPS.values()) if (d.item == item) return true;
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase boss = event.entityLiving;
        if (boss.worldObj.isRemote) return;
        Drop drop = DROPS.get(boss.getClass().getName());
        if (drop == null) return;
        Entity killer = event.source.getEntity();
        if (!(killer instanceof EntityPlayer)) return;
        if (killer instanceof FakePlayer && !drop.fakePlayers.getAsBoolean()) return;
        if (isShadowClone(boss) || othersOfKindAlive(boss)) return;
        if (boss.worldObj.rand.nextDouble() >= drop.chance.getAsDouble()) return;
        EntityItem item = new EntityItem(boss.worldObj, boss.posX, boss.posY + 0.5, boss.posZ, new ItemStack(drop.item));
        item.delayBeforeCanPickup = 10;
        event.drops.add(item);
    }

    /** The Twilight Lich's shadow clones are Liches too; only the real one counts. */
    private static boolean isShadowClone(EntityLivingBase e) {
        try {
            Method m = e.getClass().getMethod("isShadowClone");
            return Boolean.TRUE.equals(m.invoke(e));
        } catch (Throwable t) {
            return false;
        }
    }

    /** Bosses fought as a group (the six Knight Phantoms) drop once, from the last one standing. */
    private static boolean othersOfKindAlive(EntityLivingBase e) {
        if (!e.getClass().getSimpleName().equals("EntityTFKnightPhantom")) return false;
        List<?> near = e.worldObj.getEntitiesWithinAABB(e.getClass(), e.boundingBox.expand(48, 24, 48));
        for (Object o : near) {
            if (o != e && ((EntityLivingBase) o).getHealth() > 0 && !((Entity) o).isDead) return true;
        }
        return false;
    }
}
