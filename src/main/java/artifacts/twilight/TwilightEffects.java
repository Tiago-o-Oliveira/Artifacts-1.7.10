package artifacts.twilight;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import artifacts.ModConfig;
import artifacts.common.Equipped;
import artifacts.item.ItemBaubleArtifact;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Effects of the Twilight Forest boss artifacts, and the boss drops. Registered only when they exist. */
public final class TwilightEffects {

    public static final TwilightEffects INSTANCE = new TwilightEffects();

    private static final UUID NAGA_UUID = UUID.fromString("3f0b7e0c-8a51-4b8e-9d35-61a3d1e0c2a1");
    private static final UUID YETI_UUID = UUID.fromString("c4a8d2f1-2b7e-4f0a-8c19-7d5e6b3a9f02");

    private static final String LAST_HURT = "artifacts.tf.lastHurt";
    private static final String LICH_CHARGE = "artifacts.tf.lichCharge";
    private static final String SHELL_READY = "artifacts.tf.shellReady";
    private static final String SHELL_DOWN = "artifacts.tf.shellDown";

    private TwilightEffects() {}

    // ------------------------------------------------------------------ worn ticks

    /** Called from ArtifactEffects.onWornTick for the Twilight artifacts. */
    public static void onWornTick(ItemBaubleArtifact item, ItemStack stack, EntityPlayer player) {
        if (player.worldObj.isRemote) return;
        int age = player.ticksExisted;
        long now = player.worldObj.getTotalWorldTime();
        NBTTagCompound data = player.getEntityData();

        if (item == TwilightArtifacts.nagaScaleGirdle) {
            if (player.isSprinting()) ram(player, item);
        } else if (item == TwilightArtifacts.lichPhylactery) {
            if (age % 20 != 0) return;
            if (now - data.getLong(LAST_HURT) < ModConfig.lichCombatSeconds * 20L) {
                data.setInteger(LICH_CHARGE, 0);
                return;
            }
            int charge = data.getInteger(LICH_CHARGE) + 20;
            if (charge >= ModConfig.lichShieldSeconds * 20) {
                charge = 0;
                float max = ModConfig.lichShieldHearts * 2F, abs = player.getAbsorptionAmount();
                if (abs < max) {
                    player.setAbsorptionAmount(Math.min(max, abs + 2F));
                    player.worldObj.playSoundAtEntity(player, "random.orb", 0.4F, 0.5F);
                    Equipped.damage(player, item);
                }
            }
            data.setInteger(LICH_CHARGE, charge);
        } else if (item == TwilightArtifacts.hydraHeart) {
            if (age % 20 == 0 && player.getHealth() < player.getMaxHealth() * ModConfig.hydraHealthFraction) {
                player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 50, 1, true));
                Equipped.damage(player, item);
            }
        } else if (item == TwilightArtifacts.yetiFurBoots) {
            if (player.isPotionActive(Potion.moveSlowdown)) player.removePotionEffect(Potion.moveSlowdown.id);
        } else if (item == TwilightArtifacts.auroraDiadem) {
            if (age % 15 == 0) player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 319, 0, true));
            if (data.getBoolean(SHELL_DOWN) && now >= data.getLong(SHELL_READY)) {
                data.setBoolean(SHELL_DOWN, false);
                player.worldObj.playSoundAtEntity(player, "random.glass", 0.3F, 1.8F);
                particles(player, "snowballpoof", 12);
            }
        }
    }

    /** Naga Scale Girdle: sprinting into a mob hurts it and throws it aside. */
    private static void ram(EntityPlayer player, ItemBaubleArtifact item) {
        AxisAlignedBB box = player.boundingBox.expand(0.4, 0.1, 0.4);
        List<?> hit = player.worldObj.getEntitiesWithinAABBExcludingEntity(player, box);
        float yaw = player.rotationYaw * (float) Math.PI / 180F;
        for (Object o : hit) {
            if (!(o instanceof EntityLivingBase) || o instanceof EntityPlayer) continue;
            EntityLivingBase target = (EntityLivingBase) o;
            if (target == player.ridingEntity || target.riddenByEntity == player) continue;
            if (target instanceof EntityTameable && ((EntityTameable) target).func_152114_e(player)) continue;
            if (target.hurtResistantTime > target.maxHurtResistantTime / 2) continue;
            if (target.attackEntityFrom(DamageSource.causePlayerDamage(player), (float) ModConfig.nagaRamDamage)) {
                target.addVelocity(-MathHelper.sin(yaw) * 1.0, 0.3, MathHelper.cos(yaw) * 1.0);
                target.velocityChanged = true;
                player.worldObj.playSoundAtEntity(target, "mob.zombie.wood", 0.5F, 1.4F);
                Equipped.damage(player, item);
            }
        }
    }

    /** Attribute changes that must also be removed when the artifact comes off: done for every player. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.worldObj.isRemote) return;
        EntityPlayer p = event.player;
        toggle(p, SharedMonsterAttributes.knockbackResistance, NAGA_UUID, "Naga scale girdle", 1.0, 0,
            p.isSprinting() && Equipped.has(p, TwilightArtifacts.nagaScaleGirdle));
        toggle(p, SharedMonsterAttributes.movementSpeed, YETI_UUID, "Yeti fur boots", ModConfig.yetiIceSpeed, 2,
            onSnowOrIce(p) && Equipped.has(p, TwilightArtifacts.yetiFurBoots));
    }

    private static void toggle(EntityPlayer p, IAttribute attribute, UUID id, String name, double amount, int op,
        boolean on) {
        IAttributeInstance inst = p.getEntityAttribute(attribute);
        if (inst == null) return;
        AttributeModifier current = inst.getModifier(id);
        if (on && current == null) {
            AttributeModifier m = new AttributeModifier(id, name, amount, op);
            m.setSaved(false);
            inst.applyModifier(m);
        } else if (!on && current != null) {
            inst.removeModifier(current);
        }
    }

    private static boolean onSnowOrIce(EntityPlayer p) {
        int x = MathHelper.floor_double(p.posX), z = MathHelper.floor_double(p.posZ);
        int feet = MathHelper.floor_double(p.boundingBox.minY);
        Material at = p.worldObj.getBlock(x, feet, z).getMaterial();
        Material below = p.worldObj.getBlock(x, feet - 1, z).getMaterial();
        return at == Material.snow || below == Material.ice || below == Material.packedIce
            || below == Material.craftedSnow || below == Material.snow;
    }

    // ------------------------------------------------------------------ combat

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer) || event.entityLiving.worldObj.isRemote) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        DamageSource src = event.source;

        // Ur-Ghast Tear: fireballs, and ghast explosions, do nothing
        if (Equipped.has(player, TwilightArtifacts.urGhastTear)
            && ("fireball".equals(src.getDamageType()) || src.isExplosion() && src.getEntity() instanceof EntityGhast)) {
            event.setCanceled(true);
            return;
        }

        // Aurora Diadem: the frost shell stops one hit from a mob or projectile
        if (Equipped.has(player, TwilightArtifacts.auroraDiadem) && event.ammount > 0
            && (src.getEntity() != null || src.isProjectile())
            && player.hurtResistantTime <= player.maxHurtResistantTime / 2) {
            NBTTagCompound data = player.getEntityData();
            long now = player.worldObj.getTotalWorldTime();
            if (!data.getBoolean(SHELL_DOWN) || now >= data.getLong(SHELL_READY)) {
                data.setBoolean(SHELL_DOWN, true);
                data.setLong(SHELL_READY, now + ModConfig.auroraShellSeconds * 20L);
                player.worldObj.playSoundAtEntity(player, "random.glass", 0.8F, 1.2F);
                particles(player, "snowshovel", 24);
                player.hurtResistantTime = player.maxHurtResistantTime;
                Equipped.damage(player, TwilightArtifacts.auroraDiadem);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.entityLiving.worldObj.isRemote) return;
        DamageSource src = event.source;
        Entity attacker = src.getEntity();

        // the wearer's own outgoing melee hits
        if (attacker instanceof EntityPlayer && src.getSourceOfDamage() == attacker && !src.isProjectile()) {
            EntityPlayer player = (EntityPlayer) attacker;
            if (player.isSprinting() && Equipped.has(player, TwilightArtifacts.minoshroomHorn)) {
                event.ammount *= (float) ModConfig.minoshroomChargeMultiplier;
                float yaw = player.rotationYaw * (float) Math.PI / 180F;
                event.entityLiving.addVelocity(-MathHelper.sin(yaw) * 0.8, 0.45, MathHelper.cos(yaw) * 0.8);
                event.entityLiving.velocityChanged = true;
                Equipped.damage(player, TwilightArtifacts.minoshroomHorn);
            }
            if (Equipped.has(player, TwilightArtifacts.phantomGauntlet) && ModConfig.phantomMaxBonus > 0) {
                List<?> near = player.worldObj.getEntitiesWithinAABB(EntityLiving.class, player.boundingBox.expand(6, 3, 6));
                int mobs = 0;
                for (Object o : near) if (o instanceof IMob && ((EntityLiving) o).isEntityAlive()) mobs++;
                int bonus = Math.min(ModConfig.phantomMaxBonus, mobs);
                if (bonus > 0) {
                    event.ammount += bonus;
                    Equipped.damage(player, TwilightArtifacts.phantomGauntlet);
                }
            }
        }

        // the wearer being hurt
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (event.ammount > 0 && Equipped.has(player, TwilightArtifacts.lichPhylactery)) {
            player.getEntityData().setLong(LAST_HURT, player.worldObj.getTotalWorldTime());
        }
        if (src.isFireDamage() && Equipped.has(player, TwilightArtifacts.hydraHeart)) {
            event.ammount *= 0.5F;
        }
        if (attacker instanceof EntityLivingBase && attacker != player
            && attacker.getDistanceSqToEntity(player) <= 64) {
            EntityLivingBase a = (EntityLivingBase) attacker;
            if (Equipped.has(player, TwilightArtifacts.urGhastTear)) {
                a.setFire(4);
                Equipped.damage(player, TwilightArtifacts.urGhastTear);
            }
            if (Equipped.has(player, TwilightArtifacts.yetiFurBoots)) {
                a.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
                Equipped.damage(player, TwilightArtifacts.yetiFurBoots);
            }
        }
    }

    private static void particles(EntityPlayer player, String name, int count) {
        if (player.worldObj instanceof WorldServer) {
            ((WorldServer) player.worldObj).func_147487_a(name, player.posX, player.posY + 1.0, player.posZ, count,
                0.4, 0.6, 0.4, 0.05);
        }
    }

    // ------------------------------------------------------------------ boss drops

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase boss = event.entityLiving;
        if (boss.worldObj.isRemote) return;
        ItemBaubleArtifact item = TwilightArtifacts.BOSS_DROPS.get(boss.getClass().getName());
        if (item == null) return;
        Entity killer = event.source.getEntity();
        if (!(killer instanceof EntityPlayer)) return;
        if (killer instanceof FakePlayer && !ModConfig.twilightFakePlayerDrops) return;
        if (isShadowClone(boss) || otherPhantomsAlive(boss)) return;
        if (boss.worldObj.rand.nextDouble() >= ModConfig.twilightDropChance) return;
        EntityItem drop = new EntityItem(boss.worldObj, boss.posX, boss.posY + 0.5, boss.posZ, new ItemStack(item));
        drop.delayBeforeCanPickup = 10;
        event.drops.add(drop);
    }

    /** The Lich's shadow clones are Liches too; only the real one counts. */
    private static boolean isShadowClone(EntityLivingBase e) {
        try {
            Method m = e.getClass().getMethod("isShadowClone");
            return Boolean.TRUE.equals(m.invoke(e));
        } catch (Throwable t) {
            return false;
        }
    }

    /** The six Knight Phantoms are one boss: only the last one standing drops the gauntlet. */
    private static boolean otherPhantomsAlive(EntityLivingBase e) {
        if (!e.getClass().getSimpleName().equals("EntityTFKnightPhantom")) return false;
        List<?> near = e.worldObj.getEntitiesWithinAABB(e.getClass(), e.boundingBox.expand(48, 24, 48));
        for (Object o : near) {
            if (o != e && ((EntityLivingBase) o).getHealth() > 0 && !((Entity) o).isDead) return true;
        }
        return false;
    }
}
