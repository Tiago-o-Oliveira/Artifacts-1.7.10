package artifacts.common;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;

import artifacts.ModConfig;
import artifacts.entity.EntityAIAvoidWearer;
import artifacts.item.ItemBaubleArtifact;
import artifacts.loot.ArtifactLoot;
import artifacts.mixins.early.EntityLivingBaseAccessor;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Effects of every artifact. In 1.16 each item registered its own listeners; here they share one handler and ask
 * {@link Equipped} whether the player wears the item.
 */
public final class ArtifactEffects {

    public static final ArtifactEffects INSTANCE = new ArtifactEffects();

    private static final UUID HEALTH_UUID = UUID.fromString("99fa0537-90b9-481a-bc76-4650987faba3");
    private static final UUID SPEED_UUID = UUID.fromString("ac7ab816-2b08-46b6-879d-e5dea34ff305");
    private static final UUID DAMAGE_UUID = UUID.fromString("e1d6c4b7-5f39-4e57-a1bb-5c7e3d1f9a21");
    private static final UUID KNOCKBACK_UUID = UUID.fromString("5b6d7e21-3c0a-4a76-9f2e-0e6f51c4a3d8");

    private static final String HAS_FARTED = "HasFarted";
    private static final String CAN_APPLY_BONUS = "CanApplyBonus";
    private static final String ATTRACTOR_COOLDOWN = "Cooldown";

    private static Set<Integer> negativeEffects;

    private ArtifactEffects() {}

    // ------------------------------------------------------------------ worn ticks

    /** Called by Baubles every tick, on both sides, for each worn artifact. */
    public static void onWornTick(ItemBaubleArtifact item, ItemStack stack, EntityPlayer player) {
        if (item.isCosmetic()) return;
        if (artifacts.twilight.TwilightArtifacts.isTwilight(item)) {
            artifacts.twilight.TwilightEffects.onWornTick(item, stack, player);
            return;
        }
        if (artifacts.boss.BossArtifacts.isBossArtifact(item)) {
            artifacts.boss.BossEffects.onWornTick(item, stack, player);
            return;
        }
        boolean server = !player.worldObj.isRemote;
        int age = player.ticksExisted;

        if (item == ModItems.nightVisionGoggles) {
            if (server && age % 15 == 0) player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 319, 0, true));
            if (server && age % 20 == 0) Equipped.damage(player, item);
        } else if (item == ModItems.snorkel) {
            if (server && age % 15 == 0) player.addPotionEffect(new PotionEffect(Potion.waterBreathing.id, 39, 0, true));
            if (server && age % 20 == 0 && player.isInsideOfMaterial(Material.water)) Equipped.damage(player, item);
        } else if (item == ModItems.scarfOfInvisibility) {
            if (server && age % 15 == 0) player.addPotionEffect(new PotionEffect(Potion.invisibility.id, 39, 0, true));
            if (server && age % 20 == 0) Equipped.damage(player, item);
        } else if (item == ModItems.bunnyHoppers) {
            int level = ModConfig.bunnyJumpBoostLevel - 1;
            if (server && age % 15 == 0 && level >= 0) {
                player.addPotionEffect(new PotionEffect(Potion.jump.id, 39, level, true));
            }
        } else if (item == ModItems.charmOfSinking) {
            if (server && age % 20 == 0 && player.isInsideOfMaterial(Material.water)) Equipped.damage(player, item);
        } else if (item == ModItems.flippers) {
            if (server && age % 20 == 0 && player.isInWater() && !player.onGround) Equipped.damage(player, item);
        } else if (item == ModItems.crossNecklace) {
            if (!server) return;
            NBTTagCompound tag = tag(stack);
            if (player.hurtResistantTime <= 10) {
                tag.setBoolean(CAN_APPLY_BONUS, true);
            } else if (tag.getBoolean(CAN_APPLY_BONUS)) {
                player.hurtResistantTime += ModConfig.crossNecklaceInvincibilityBonus;
                tag.setBoolean(CAN_APPLY_BONUS, false);
                Equipped.damage(player, item);
            }
        } else if (item == ModItems.antidoteVessel) {
            if (server) tickAntidote(player, item);
        } else if (item == ModItems.universalAttractor) {
            if (server) tickAttractor(player, stack, item);
        } else if (item == ModItems.whoopeeCushion) {
            if (!server) return;
            NBTTagCompound tag = tag(stack);
            boolean sneaking = player.isSneaking();
            if (tag.getBoolean(HAS_FARTED) && !sneaking) {
                tag.setBoolean(HAS_FARTED, false);
            } else if (!tag.getBoolean(HAS_FARTED) && sneaking) {
                tag.setBoolean(HAS_FARTED, true);
                if (player.getRNG().nextFloat() < ModConfig.whoopeeFlatulence) {
                    player.worldObj.playSoundAtEntity(player, "artifacts:item.whoopee_cushion.fart", 1,
                        0.9F + player.getRNG().nextFloat() * 0.2F);
                    Equipped.damage(player, item);
                }
            }
        } else if (item == ModItems.runningShoes) {
            if (server && age % 20 == 0 && player.isSprinting()) Equipped.damage(player, item);
        } else if (item == ModItems.aquaDashers) {
            if (server && age % 20 == 0 && Movement.isSprintingOnFluid(player)) Equipped.damage(player, item);
        }
    }

    private static NBTTagCompound tag(ItemStack stack) {
        if (stack.stackTagCompound == null) stack.stackTagCompound = new NBTTagCompound();
        return stack.stackTagCompound;
    }

    private static Set<Integer> negativeEffects() {
        if (negativeEffects == null) {
            Set<Integer> set = new HashSet<>();
            for (String s : ModConfig.antidoteNegativeEffects) {
                s = s.trim();
                try {
                    set.add(Integer.parseInt(s));
                    continue;
                } catch (NumberFormatException ignored) {}
                for (Potion p : Potion.potionTypes) {
                    if (p != null && p.getName().equals(s)) set.add(p.id);
                }
            }
            negativeEffects = set;
        }
        return negativeEffects;
    }

    private static void tickAntidote(EntityPlayer player, ItemBaubleArtifact item) {
        int max = ModConfig.antidoteMaxEffectDuration;
        List<PotionEffect> toShorten = new ArrayList<>();
        for (Object o : player.getActivePotionEffects()) {
            PotionEffect e = (PotionEffect) o;
            if (negativeEffects().contains(e.getPotionID()) && e.getDuration() > max) toShorten.add(e);
        }
        for (PotionEffect e : toShorten) {
            Equipped.damage(player, item);
            player.removePotionEffect(e.getPotionID());
            if (max > 0) {
                player.addPotionEffect(new PotionEffect(e.getPotionID(), max, e.getAmplifier(), e.getIsAmbient()));
            }
        }
    }

    private static void tickAttractor(EntityPlayer player, ItemStack stack, ItemBaubleArtifact item) {
        NBTTagCompound tag = tag(stack);
        int cooldown = tag.getInteger(ATTRACTOR_COOLDOWN);
        if (cooldown > 0) {
            tag.setInteger(ATTRACTOR_COOLDOWN, cooldown - 1);
            return;
        }
        double px = player.posX, py = player.boundingBox.minY + 0.75, pz = player.posZ;
        int r = ModConfig.attractorRange;
        List<?> items = player.worldObj.getEntitiesWithinAABB(EntityItem.class,
            AxisAlignedBB.getBoundingBox(px - r, py - r, pz - r, px + r, py + r, pz + r));
        int pulled = 0;
        for (Object o : items) {
            EntityItem e = (EntityItem) o;
            if (e.isDead || e.delayBeforeCanPickup > 0 || e.getEntityData().getBoolean("PreventRemoteMovement")) continue;
            if (pulled++ > 200) break;
            double dx = px - e.posX, dy = py - (e.posY + e.height / 2), dz = pz - e.posZ;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len > 1) {
                dx /= len;
                dy /= len;
                dz /= len;
            }
            double m = ModConfig.attractorMotionMultiplier;
            e.motionX = dx * m;
            e.motionY = dy * m;
            e.motionZ = dz * m;
            e.velocityChanged = true;
        }
    }

    // ------------------------------------------------------------------ player tick (attributes)

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        EntityPlayer player = event.player;
        PlayerData data = PlayerData.get(player);

        if (player.isInWater() || player.handleLavaMovement()) {
            data.wet = true;
        } else if (player.onGround || player.capabilities.isFlying) {
            data.wet = false;
        }

        boolean sprintingShoes = Equipped.has(player, ModItems.runningShoes) && player.isSprinting();
        if (sprintingShoes) {
            player.stepHeight = Math.max(player.stepHeight, 1.1F);
        } else if (player.stepHeight == 1.1F) {
            player.stepHeight = 0.5F;
        }

        // helium flamingo timer (both sides: the client needs it for the HUD and for ending the flight)
        if (data.flying) {
            player.fallDistance = 0;
            if (!Equipped.has(player, ModItems.heliumFlamingo)) {
                data.stopFlying();
            } else if (!player.isInsideOfMaterial(Material.water)) {
                if (player.ticksExisted % 20 == 0) Equipped.damage(player, ModItems.heliumFlamingo);
                if (!player.capabilities.disableDamage && ModConfig.flamingoMaxFlightTime > 0) data.flightTime++;
            }
        } else if (data.flightTime < 0) {
            data.flightTime = data.flightTime < -ModConfig.flamingoRechargeTime ? -ModConfig.flamingoRechargeTime
                : data.flightTime + 1;
        }

        if (player.worldObj.isRemote) return;

        setModifier(player, SharedMonsterAttributes.movementSpeed, SPEED_UUID, "artifacts:running_shoes_movement_speed",
            ModConfig.runningShoesSpeedMultiplier, 2, sprintingShoes);
        setModifier(player, SharedMonsterAttributes.attackDamage, DAMAGE_UUID, "artifacts:power_glove_attack_damage",
            ModConfig.powerGloveAttackDamageBonus, 0, Equipped.has(player, ModItems.powerGlove));
        setModifier(player, SharedMonsterAttributes.knockbackResistance, KNOCKBACK_UUID,
            "artifacts:steadfast_spikes_knockback_resistance", 1, 0, Equipped.has(player, ModItems.steadfastSpikes));
        boolean heart = Equipped.has(player, ModItems.crystalHeart);
        if (setModifier(player, SharedMonsterAttributes.maxHealth, HEALTH_UUID, "artifacts:crystal_heart_health_bonus",
            ModConfig.crystalHeartHealthBonus, 0, heart, true) && !heart && player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

    }

    /** @return true if the modifier was added or removed. */
    private static boolean setModifier(EntityPlayer player, IAttribute attribute, UUID uuid, String name, double amount,
        int op, boolean active) {
        return setModifier(player, attribute, uuid, name, amount, op, active, false);
    }

    private static boolean setModifier(EntityPlayer player, IAttribute attribute, UUID uuid, String name, double amount,
        int op, boolean active, boolean saved) {
        IAttributeInstance inst = player.getEntityAttribute(attribute);
        if (inst == null) return false;
        AttributeModifier current = inst.getModifier(uuid);
        if (active) {
            if (current != null && current.getAmount() == amount) return false;
            if (current != null) inst.removeModifier(current);
            inst.applyModifier(new AttributeModifier(uuid, name, amount, op).setSaved(saved));
            return true;
        } else if (current != null) {
            inst.removeModifier(current);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ combat

    static EntityLivingBase attacker(DamageSource source) {
        Entity e = source.getEntity();
        return e instanceof EntityLivingBase ? (EntityLivingBase) e : null;
    }

    static boolean isMelee(DamageSource source) {
        return source instanceof EntityDamageSource && !(source instanceof EntityDamageSourceIndirect)
            && !source.isProjectile() && ("player".equals(source.damageType) || "mob".equals(source.damageType));
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        EntityLivingBase target = event.entityLiving;
        if (target.worldObj.isRemote) return;
        EntityLivingBase attacker = attacker(event.source);

        // pendants (target wears them)
        if (target instanceof EntityPlayer && event.ammount >= 1 && attacker != null && attacker != target) {
            EntityPlayer wearer = (EntityPlayer) target;
            if (Equipped.has(wearer, ModItems.shockPendant) && wearer.getRNG().nextDouble() < ModConfig.shockStrikeChance) {
                int x = MathHelper.floor_double(attacker.posX), y = MathHelper.floor_double(attacker.posY),
                    z = MathHelper.floor_double(attacker.posZ);
                if (attacker.worldObj.canBlockSeeTheSky(x, y, z)) {
                    attacker.worldObj.addWeatherEffect(new EntityLightningBolt(attacker.worldObj, x + 0.5, y, z + 0.5));
                }
                Equipped.damage(wearer, ModItems.shockPendant);
            }
            if (Equipped.has(wearer, ModItems.flamePendant) && wearer.getRNG().nextDouble() < ModConfig.flameStrikeChance) {
                if (!attacker.isImmuneToFire()) attacker.setFire(ModConfig.flameFireDuration);
                Equipped.damage(wearer, ModItems.flamePendant);
            }
            if (Equipped.has(wearer, ModItems.thornPendant) && wearer.getRNG().nextDouble() < ModConfig.thornStrikeChance) {
                int min = ModConfig.thornMinDamage, max = ModConfig.thornMaxDamage;
                attacker.attackEntityFrom(DamageSource.causeThornsDamage(wearer),
                    min + wearer.getRNG().nextInt(max - min + 1));
                Equipped.damage(wearer, ModItems.thornPendant);
            }
        }
        if (target instanceof EntityPlayer && isMelee(event.source)
            && Equipped.has(target, ModItems.steadfastSpikes)) {
            Equipped.damage((EntityPlayer) target, ModItems.steadfastSpikes);
        }

        // gloves (attacker wears them)
        if (!(attacker instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) attacker;
        boolean melee = isMelee(event.source);
        if (melee && Equipped.has(player, ModItems.feralClaws)) Equipped.damage(player, ModItems.feralClaws);
        if (melee && Equipped.has(player, ModItems.powerGlove)) Equipped.damage(player, ModItems.powerGlove);
        if (melee && Equipped.has(player, ModItems.fireGauntlet) && !target.isImmuneToFire()) {
            target.setFire(ModConfig.fireGauntletFireDuration);
            Equipped.damage(player, ModItems.fireGauntlet);
        }
        if (Equipped.has(player, ModItems.pocketPiston)) {
            float k = (float) ModConfig.pocketPistonKnockbackBonus;
            float yaw = player.rotationYaw * (float) Math.PI / 180F;
            target.addVelocity(-MathHelper.sin(yaw) * k * 0.5F, 0.1D, MathHelper.cos(yaw) * k * 0.5F);
            target.velocityChanged = true;
            Equipped.damage(player, ModItems.pocketPiston);
        }
        if (target instanceof EntityCreeper && Equipped.has(player, ModItems.kittySlippers)) {
            Equipped.damage(player, ModItems.kittySlippers);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.entityLiving;
        if (target.worldObj.isRemote) return;
        EntityLivingBase attacker = attacker(event.source);

        if (target instanceof EntityPlayer) {
            EntityPlayer wearer = (EntityPlayer) target;
            PlayerData data = PlayerData.get(wearer);
            if (event.ammount >= 1 && Equipped.has(wearer, ModItems.panicNecklace)) {
                int duration = ModConfig.panicSpeedDuration, level = ModConfig.panicSpeedLevel - 1;
                if (duration > 0 && level >= 0) {
                    wearer.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, duration, level));
                    Equipped.damage(wearer, ModItems.panicNecklace);
                }
            }
            if (event.ammount >= 1 && event.source.isFireDamage() && Equipped.has(wearer, ModItems.obsidianSkull)
                && wearer.worldObj.getTotalWorldTime() >= data.obsidianSkullCooldownEnd) {
                wearer.addPotionEffect(
                    new PotionEffect(Potion.fireResistance.id, ModConfig.obsidianSkullFireResistanceDuration, 0));
                data.obsidianSkullCooldownEnd = wearer.worldObj.getTotalWorldTime() + ModConfig.obsidianSkullCooldown;
                Equipped.damage(wearer, ModItems.obsidianSkull);
            }
        }

        // feral claws: 1.7.10 has no attack speed, so shorten the target's invulnerability after a melee hit
        if (attacker instanceof EntityPlayer && isMelee(event.source) && Equipped.has(attacker, ModItems.feralClaws)) {
            target.hurtResistantTime = Math.max(0,
                target.maxHurtResistantTime - ModConfig.feralClawsInvulnerabilityReduction);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingHurtLate(LivingHurtEvent event) {
        if (event.isCanceled() || event.entityLiving.worldObj.isRemote) return;
        EntityLivingBase target = event.entityLiving;
        if (target instanceof EntityPlayer && event.ammount >= 1 && Equipped.has(target, ModItems.crystalHeart)) {
            Equipped.damage((EntityPlayer) target, ModItems.crystalHeart, (int) event.ammount);
        }
        EntityLivingBase attacker = attacker(event.source);
        if (attacker instanceof EntityPlayer && isMelee(event.source)
            && Equipped.has(attacker, ModItems.vampiricGlove)) {
            float dealt = Math.min(event.ammount, target.getHealth());
            float absorbed = Math.min(ModConfig.vampiricMaxHealthAbsorbed,
                (float) ModConfig.vampiricAbsorptionRatio * dealt);
            if (absorbed > 0) {
                attacker.heal(absorbed);
                Equipped.damage((EntityPlayer) attacker, ModItems.vampiricGlove);
            }
        }
    }

    @SubscribeEvent
    public void onLightning(EntityStruckByLightningEvent event) {
        if (Equipped.has(event.entity, ModItems.shockPendant)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        EntityLivingBase dead = event.entityLiving;
        if (dead.worldObj.isRemote) return;
        Entity killer = event.source.getEntity();
        if (!(killer instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) killer;
        String type = EntityList.getEntityString(dead);
        if (type == null) type = dead.getClass().getName();
        PlayerData data = PlayerData.get(player);
        data.addKill(type);

        if (Equipped.has(player, ModItems.superstitiousHat)) Equipped.damage(player, ModItems.superstitiousHat);

        if (!(dead instanceof EntityPlayer) && Equipped.has(player, ModItems.goldenHook)
            && dead.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            int original = ((EntityLivingBaseAccessor) dead).artifacts$getExperiencePoints(player);
            double maxRatio = ModConfig.goldenHookMaxKillRatio;
            double t = Math.max(0, (maxRatio - data.killRatio(type)) / maxRatio);
            double multiplier = ModConfig.goldenHookMinMultiplier
                + t * (ModConfig.goldenHookMaxMultiplier - ModConfig.goldenHookMinMultiplier);
            int bonus = (int) Math.min(ModConfig.goldenHookMaxExperience, multiplier * original);
            while (bonus > 0) {
                int split = EntityXPOrb.getXPSplit(bonus);
                bonus -= split;
                dead.worldObj.spawnEntityInWorld(new EntityXPOrb(dead.worldObj, dead.posX, dead.posY, dead.posZ, split));
            }
            Equipped.damage(player, ModItems.goldenHook);
        }
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase dead = event.entityLiving;
        if (dead.worldObj.isRemote || !(dead instanceof EntityCow) || dead instanceof EntityMooshroom) return;
        if (!(event.source.getEntity() instanceof EntityPlayer) || !event.recentlyHit) return;
        if (ArtifactLoot.roll(dead.getRNG(), ModConfig.everlastingBeefCowChance)) {
            EntityItem drop = new EntityItem(dead.worldObj, dead.posX, dead.posY, dead.posZ,
                new ItemStack(ModItems.everlastingBeef));
            drop.delayBeforeCanPickup = 10;
            event.drops.add(drop);
        }
    }

    // ------------------------------------------------------------------ movement

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingFallFirst(LivingFallEvent event) {
        if (Equipped.has(event.entityLiving, ModItems.cloudInABottle)) {
            event.distance = Math.max(0, event.distance - 3);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onLivingFall(LivingFallEvent event) {
        if (ModConfig.bunnyCancelFallDamage && Equipped.has(event.entityLiving, ModItems.bunnyHoppers)) {
            event.distance = 0;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (event.entityLiving instanceof EntityPlayer && Equipped.has(event.entityLiving, ModItems.bunnyHoppers)) {
            Equipped.damage((EntityPlayer) event.entityLiving, ModItems.bunnyHoppers);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.entityLiving;
        if (entity instanceof EntityPlayer) {
            Movement.preMove((EntityPlayer) entity);
        } else if (entity instanceof EntityCreeper && !entity.worldObj.isRemote) {
            EntityLivingBase revenge = entity.getAITarget();
            if (revenge != null && Equipped.has(revenge, ModItems.kittySlippers)) entity.setRevengeTarget(null);
        }
    }

    // ------------------------------------------------------------------ creepers

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.entity instanceof EntityCreeper && !event.world.isRemote && !ModItems.kittySlippers.isCosmetic()) {
            EntityCreeper creeper = (EntityCreeper) event.entity;
            creeper.tasks.addTask(3, new EntityAIAvoidWearer(creeper, ModItems.kittySlippers, 6.0F, 1.0D, 1.2D));
        }
    }

    @SubscribeEvent
    public void onSetAttackTarget(LivingSetAttackTargetEvent event) {
        if (event.entityLiving instanceof EntityCreeper && event.target != null
            && Equipped.has(event.target, ModItems.kittySlippers)) {
            ((EntityCreeper) event.entityLiving).setAttackTarget(null);
        }
    }

    // ------------------------------------------------------------------ mining

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBreakSpeedHigh(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.entityPlayer;
        if (Equipped.has(player, ModItems.charmOfSinking) && player.isInsideOfMaterial(Material.water)
            && !EnchantmentHelper.getAquaAffinityModifier(player)) {
            event.newSpeed *= 5;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onBreakSpeedLow(PlayerEvent.BreakSpeed event) {
        if (Equipped.has(event.entityPlayer, ModItems.diggingClaws) && clawsCanHarvest(event.block, event.metadata)) {
            event.newSpeed += (float) ModConfig.diggingClawsMiningSpeedBonus;
        }
    }

    @SubscribeEvent
    public void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        if (!event.success && Equipped.has(event.entityPlayer, ModItems.diggingClaws)) {
            event.success = event.block.getHarvestLevel(0) <= ModConfig.diggingClawsHarvestLevel - 1;
        }
    }

    private static boolean clawsCanHarvest(Block block, int meta) {
        if (block.getHarvestLevel(meta) > ModConfig.diggingClawsHarvestLevel - 1) return false;
        String tool = block.getHarvestTool(meta);
        if (tool == null) return true;
        for (String t : ModConfig.diggingClawsToolTypes) {
            if (t.equals("*") || t.equals(tool)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (player == null || event.world.isRemote) return;
        if (Equipped.has(player, ModItems.luckyScarf)) Equipped.damage(player, ModItems.luckyScarf);
        if (Equipped.has(player, ModItems.diggingClaws)) Equipped.damage(player, ModItems.diggingClaws);
    }

    // ------------------------------------------------------------------ items

    private static boolean isDrinkable(ItemStack stack) {
        if (stack == null) return false;
        EnumAction action = stack.getItemUseAction();
        return action == EnumAction.drink || action == EnumAction.eat && ModConfig.enableFastEating;
    }

    private static boolean wearsDrinkingHat(EntityPlayer player) {
        return Equipped.has(player, ModItems.drinkingHatPlastic) || Equipped.has(player, ModItems.drinkingHatNovelty);
    }

    @SubscribeEvent
    public void onUseItemStart(PlayerUseItemEvent.Start event) {
        if (isDrinkable(event.item) && wearsDrinkingHat(event.entityPlayer)) {
            event.duration = Math.max(1, (int) (event.duration * ModConfig.drinkingDurationMultiplier));
        }
    }

    @SubscribeEvent
    public void onUseItemFinish(PlayerUseItemEvent.Finish event) {
        if (event.entityPlayer.worldObj.isRemote || !isDrinkable(event.item)) return;
        if (Equipped.has(event.entityPlayer, ModItems.drinkingHatPlastic)) {
            Equipped.damage(event.entityPlayer, ModItems.drinkingHatPlastic);
        }
        if (Equipped.has(event.entityPlayer, ModItems.drinkingHatNovelty)) {
            Equipped.damage(event.entityPlayer, ModItems.drinkingHatNovelty);
        }
    }

    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        int cooldown = ModConfig.attractorCooldown;
        if (cooldown <= 0 || event.player == null || ModItems.universalAttractor.isCosmetic()) return;
        ItemStack s = Equipped.find(event.player, ModItems.universalAttractor);
        if (s != null) tag(s).setInteger(ATTRACTOR_COOLDOWN, cooldown);
    }

    @SubscribeEvent
    public void onItemPickup(cpw.mods.fml.common.gameevent.PlayerEvent.ItemPickupEvent event) {
        if (Equipped.has(event.player, ModItems.universalAttractor)) {
            Equipped.damage(event.player, ModItems.universalAttractor);
        }
    }

    // ------------------------------------------------------------------ sounds

    @SubscribeEvent
    public void onPlaySound(PlaySoundAtEntityEvent event) {
        if (!ModConfig.modifyHurtSounds || !"game.player.hurt".equals(event.name)) return;
        if (!(event.entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entity;
        if (Equipped.wears(player, ModItems.kittySlippers)) {
            event.name = "mob.cat.hitt";
        } else if (Equipped.wears(player, ModItems.bunnyHoppers)) {
            event.name = "mob.bat.hurt";
        }
    }

    // ------------------------------------------------------------------ clone

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        PlayerData.get(event.entityPlayer).copyFrom(PlayerData.get(event.original));
    }

    @SubscribeEvent
    public void onConstructing(net.minecraftforge.event.entity.EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer && event.entity.getExtendedProperties(PlayerData.KEY) == null) {
            event.entity.registerExtendedProperties(PlayerData.KEY, new PlayerData());
        }
    }

    static boolean isServerPlayer(Entity e) {
        return e instanceof EntityPlayerMP;
    }
}
