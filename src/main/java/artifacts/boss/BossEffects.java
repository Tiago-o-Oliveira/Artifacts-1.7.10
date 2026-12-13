package artifacts.boss;

import java.util.List;
import java.util.UUID;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;

import artifacts.ModConfig;
import artifacts.common.Equipped;
import artifacts.item.ItemBaubleArtifact;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Effects of the Thaumcraft and Witchery boss artifacts. */
public final class BossEffects {

    public static final BossEffects INSTANCE = new BossEffects();

    private static final UUID CORE_UUID = UUID.fromString("6e2b1f0a-93c4-4d8e-b1a7-0f5c2d9e8a34");

    private static final String LILITH_READY = "artifacts.boss.lilithReady";
    private static final String YAGA_READY = "artifacts.boss.yagaReady";
    /** On a mob: it was hit by a Reaper's Cowl wearer, so it may fight back. */
    private static final String PROVOKED = "artifacts.boss.provoked";

    private BossEffects() {}

    // ------------------------------------------------------------------ worn ticks

    public static void onWornTick(ItemBaubleArtifact item, ItemStack stack, EntityPlayer player) {
        if (player.worldObj.isRemote) return;
        int age = player.ticksExisted;

        if (item == BossArtifacts.wardenEye) {
            if (player.isPotionActive(Potion.wither)) player.removePotionEffect(Potion.wither.id);
            if (player.isPotionActive(Potion.blindness)) player.removePotionEffect(Potion.blindness.id);
        } else if (item == BossArtifacts.taintTendril) {
            if (player.isPotionActive(Potion.poison)) player.removePotionEffect(Potion.poison.id);
        } else if (item == BossArtifacts.huntsmanHorn) {
            ItemStack held = player.getHeldItem();
            if (age % 10 == 0 && held != null && held.getItem() == Items.bow) {
                player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 30, 0, true));
            }
        } else if (item == BossArtifacts.reaperCowl) {
            if (age % 10 == 0) calmUndead(player);
        }
    }

    /** Reaper's Cowl: undead that are after the wearer, and were not provoked, lose interest. */
    private static void calmUndead(EntityPlayer player) {
        List<?> near = player.worldObj.getEntitiesWithinAABB(EntityLiving.class, player.boundingBox.expand(24, 12, 24));
        for (Object o : near) {
            EntityLiving mob = (EntityLiving) o;
            if (!mob.isEntityUndead() || isProvoked(mob, player)) continue;
            if (mob.getAttackTarget() == player) mob.setAttackTarget(null);
            if (mob instanceof EntityCreature && ((EntityCreature) mob).getEntityToAttack() == player) {
                ((EntityCreature) mob).setTarget(null);
            }
        }
    }

    private static boolean isProvoked(EntityLivingBase mob, EntityPlayer player) {
        return player.getUniqueID().toString().equals(mob.getEntityData().getString(PROVOKED));
    }

    @SubscribeEvent
    public void onSetTarget(LivingSetAttackTargetEvent event) {
        if (!(event.target instanceof EntityPlayer) || !(event.entityLiving instanceof EntityLiving)) return;
        EntityLiving mob = (EntityLiving) event.entityLiving;
        EntityPlayer player = (EntityPlayer) event.target;
        if (mob.worldObj.isRemote || !mob.isEntityUndead() || isProvoked(mob, player)) return;
        if (Equipped.has(player, BossArtifacts.reaperCowl)) mob.setAttackTarget(null);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.worldObj.isRemote) return;
        EntityPlayer p = event.player;
        IAttributeInstance inst = p.getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
        if (inst == null) return;
        boolean on = Equipped.has(p, BossArtifacts.eldritchCore);
        AttributeModifier current = inst.getModifier(CORE_UUID);
        if (on && current == null) {
            AttributeModifier m = new AttributeModifier(CORE_UUID, "Eldritch golem core", 0.5, 0);
            m.setSaved(false);
            inst.applyModifier(m);
        } else if (!on && current != null) {
            inst.removeModifier(current);
        }
    }

    // ------------------------------------------------------------------ combat

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.entityLiving;
        if (target.worldObj.isRemote) return;
        DamageSource src = event.source;
        Entity attacker = src.getEntity();

        // ---- the wearer dealing damage
        if (attacker instanceof EntityPlayer && attacker != target) {
            EntityPlayer player = (EntityPlayer) attacker;
            boolean melee = src.getSourceOfDamage() == player && !src.isProjectile();
            if (melee && Equipped.has(player, BossArtifacts.taintTendril)) {
                target.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 1));
                Equipped.damage(player, BossArtifacts.taintTendril);
            }
            if (target.isEntityUndead() && Equipped.has(player, BossArtifacts.reaperCowl)) {
                event.ammount *= 1F + (float) ModConfig.reaperUndeadBonus;
                target.getEntityData().setString(PROVOKED, player.getUniqueID().toString());
                Equipped.damage(player, BossArtifacts.reaperCowl);
            }
            if (src.isProjectile() && Equipped.has(player, BossArtifacts.huntsmanHorn)) {
                event.ammount *= 1F + (float) ModConfig.huntsmanProjectileBonus;
                Equipped.damage(player, BossArtifacts.huntsmanHorn);
            }
        }

        // ---- the wearer taking damage
        if (!(target instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) target;
        if (Equipped.has(player, BossArtifacts.eldritchCore) && event.ammount > 0) {
            event.ammount *= 1F - (float) ModConfig.eldritchCoreReduction;
            Equipped.damage(player, BossArtifacts.eldritchCore);
        }
        if (attacker instanceof EntityLivingBase && attacker instanceof IMob
            && attacker.getDistanceSqToEntity(player) <= 64 && Equipped.has(player, BossArtifacts.wardenEye)) {
            ((EntityLivingBase) attacker).addPotionEffect(new PotionEffect(Potion.weakness.id, 80, 1));
            Equipped.damage(player, BossArtifacts.wardenEye);
        }
        if (Equipped.has(player, BossArtifacts.yagaKnot)
            && player.getHealth() - event.ammount < player.getMaxHealth() * 0.25F) {
            NBTTagCompound data = player.getEntityData();
            long now = player.worldObj.getTotalWorldTime();
            if (now >= data.getLong(YAGA_READY) && escape(player)) {
                data.setLong(YAGA_READY, now + ModConfig.yagaCooldownSeconds * 20L);
                Equipped.damage(player, BossArtifacts.yagaKnot);
            }
        }
    }

    /** Baba Yaga's Knot: a short random teleport to safe ground, like Baba Yaga's own escapes. */
    private static boolean escape(EntityPlayer player) {
        World world = player.worldObj;
        int range = ModConfig.yagaRange;
        double ox = player.posX, oy = player.posY, oz = player.posZ;
        for (int attempt = 0; attempt < 24; attempt++) {
            int x = MathHelper.floor_double(ox) + world.rand.nextInt(range * 2 + 1) - range;
            int z = MathHelper.floor_double(oz) + world.rand.nextInt(range * 2 + 1) - range;
            int y = MathHelper.floor_double(oy) + world.rand.nextInt(9) - 4;
            if (!world.blockExists(x, y, z)) continue;
            // drop to the ground below, at most 8 blocks
            int floor = y;
            while (floor > 1 && y - floor < 8 && !world.getBlock(x, floor - 1, z).getMaterial().blocksMovement()) floor--;
            Material ground = world.getBlock(x, floor - 1, z).getMaterial();
            if (!ground.blocksMovement() || ground == Material.lava) continue;
            double nx = x + 0.5, nz = z + 0.5;
            AxisAlignedBB box = player.boundingBox.copy().offset(nx - ox, floor - oy, nz - oz);
            if (!world.getCollidingBoundingBoxes(player, box).isEmpty() || world.isAnyLiquid(box)) continue;
            world.playSoundEffect(ox, oy, oz, "mob.endermen.portal", 1F, 1F);
            particles(world, ox, oy, oz);
            if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).playerNetServerHandler.setPlayerLocation(nx, floor, nz, player.rotationYaw,
                    player.rotationPitch);
            } else {
                player.setPositionAndUpdate(nx, floor, nz);
            }
            player.fallDistance = 0;
            world.playSoundAtEntity(player, "mob.endermen.portal", 1F, 1F);
            particles(world, nx, floor, nz);
            return true;
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingDeath(LivingDeathEvent event) {
        EntityLivingBase dead = event.entityLiving;
        if (dead.worldObj.isRemote) return;

        // Lilith's Pact: cheat death
        if (dead instanceof EntityPlayer && Equipped.has(dead, BossArtifacts.lilithPact)
            && event.source != DamageSource.outOfWorld) {
            EntityPlayer player = (EntityPlayer) dead;
            NBTTagCompound data = player.getEntityData();
            long now = player.worldObj.getTotalWorldTime();
            if (now >= data.getLong(LILITH_READY)) {
                data.setLong(LILITH_READY, now + ModConfig.lilithCooldownSeconds * 20L);
                player.setHealth(ModConfig.lilithHealth);
                player.extinguish();
                player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 200, 0));
                player.worldObj.playSoundAtEntity(player, "mob.wither.spawn", 0.6F, 1.6F);
                if (player.worldObj instanceof WorldServer) {
                    ((WorldServer) player.worldObj).func_147487_a("flame", player.posX, player.posY + 1, player.posZ,
                        40, 0.5, 1, 0.5, 0.05);
                }
                Equipped.damage(player, BossArtifacts.lilithPact);
                event.setCanceled(true);
                return;
            }
        }

        // Crimson Praetor's Crest: each kill empowers the wearer
        Entity killer = event.source.getEntity();
        if (killer instanceof EntityPlayer && killer != dead && Equipped.has(killer, BossArtifacts.praetorCrest)) {
            EntityPlayer player = (EntityPlayer) killer;
            int ticks = ModConfig.praetorSeconds * 20;
            player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, ticks, 0));
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, ticks, 0));
            Equipped.damage(player, BossArtifacts.praetorCrest);
        }
    }

    private static void particles(World world, double x, double y, double z) {
        if (world instanceof WorldServer) {
            ((WorldServer) world).func_147487_a("portal", x, y + 1, z, 32, 0.4, 0.8, 0.4, 0.3);
        }
    }
}
