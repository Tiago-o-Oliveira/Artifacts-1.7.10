package artifacts.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import artifacts.loot.ArtifactLoot;

/**
 * The mimic: a chest that hops at players and bites. Port of the 1.16 entity using the old (pre-task) AI, like
 * slimes in 1.7.10.
 */
public class EntityMimic extends EntityLiving implements IMob {

    private static final int DW_DORMANT = 16;
    private static final int DW_TICKS_IN_AIR = 17;

    public int ticksInAir;
    public int attackCooldown;
    private EntityPlayer target;
    private float wantedYaw;
    private int jumpDelay;
    private int nextRandomFacing;
    private double speedModifier;

    public EntityMimic(World world) {
        super(world);
        setSize(14 / 16F, 14 / 16F);
        experienceValue = 10;
        jumpDelay = rand.nextInt(320) + 640;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(DW_DORMANT, (byte) 0);
        dataWatcher.addObject(DW_TICKS_IN_AIR, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(60);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.8);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.8);
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
    }

    /** Facing one of the four horizontal directions, as placed in a campsite. */
    public void setFacing(int quarter) {
        rotationYaw = wantedYaw = quarter * 90;
        rotationYawHead = renderYawOffset = prevRotationYaw = rotationYaw;
    }

    public boolean isDormant() {
        return dataWatcher.getWatchableObjectByte(DW_DORMANT) != 0;
    }

    public void setDormant(boolean dormant) {
        dataWatcher.updateObject(DW_DORMANT, (byte) (dormant ? 1 : 0));
    }

    /** Ticks spent in the air; drives the open-mouth animation on both sides. */
    public int getTicksInAir() {
        return worldObj.isRemote ? dataWatcher.getWatchableObjectInt(DW_TICKS_IN_AIR) : ticksInAir;
    }

    @Override
    protected boolean isAIEnabled() {
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
            setDead();
        }
        super.onUpdate();
        if (worldObj.isRemote) return;
        if (isInWater()) {
            ticksInAir = 0;
            if (isDormant()) setDormant(false);
        } else if (!onGround) {
            ticksInAir++;
        } else if (ticksInAir > 0) {
            playSound("artifacts:entity.mimic.close", getSoundVolume(), getSoundPitch());
            ticksInAir = 0;
        }
        if (dataWatcher.getWatchableObjectInt(DW_TICKS_IN_AIR) != ticksInAir) {
            dataWatcher.updateObject(DW_TICKS_IN_AIR, ticksInAir);
        }
        if (attackCooldown > 0) attackCooldown--;
    }

    private void setTarget(EntityPlayer player) {
        if (player != null) setDormant(false);
        target = player;
    }

    private boolean isValidTarget(EntityPlayer p) {
        return p != null && p.isEntityAlive() && !p.capabilities.disableDamage
            && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
            && getDistanceSqToEntity(p) < sq(getEntityAttribute(SharedMonsterAttributes.followRange).getAttributeValue());
    }

    private static double sq(double d) {
        return d * d;
    }

    /** Turn toward the wanted direction; if asked to jump, jump soon. */
    private void setDirection(float yaw, boolean jump) {
        wantedYaw = yaw;
        if (jump && jumpDelay > 10) jumpDelay = 10;
    }

    @Override
    protected void updateEntityActionState() {
        ++entityAge;
        // targeting
        if (target != null && !isValidTarget(target)) target = null;
        if (target == null && ticksExisted % 5 == 0) {
            double range = getEntityAttribute(SharedMonsterAttributes.followRange).getAttributeValue();
            EntityPlayer p = worldObj.getClosestVulnerablePlayerToEntity(this, range);
            if (p != null && isValidTarget(p) && canEntityBeSeen(p)
                && (!isDormant() || getDistanceToEntity(p) < range / 2.5)) {
                setTarget(p);
            }
        }

        isJumping = false;
        speedModifier = 0;
        boolean inFluid = isInWater() || handleLavaMovement();

        if (target != null) {
            faceEntity(target, 10, 10);
            setDirection(rotationYaw, true);
        } else if (onGround || inFluid) {
            if (--nextRandomFacing <= 0) {
                nextRandomFacing = 480 + rand.nextInt(320);
                float yaw = isDormant() ? Math.round(rotationYaw / 90) * 90 : rand.nextInt(4) * 90;
                setDirection(yaw, false);
            }
        }

        if (inFluid) {
            if (rand.nextFloat() < 0.8F) isJumping = true;
            speedModifier = 1.2;
        } else if (!isDormant() && ridingEntity == null) {
            speedModifier = 1;
        }

        rotationYaw = approach(rotationYaw, wantedYaw, 90);
        rotationYawHead = renderYawOffset = rotationYaw;

        float speed = (float) (speedModifier
            * getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
        moveStrafing = 0;
        if (speedModifier <= 0) {
            moveForward = 0;
        } else if (onGround) {
            if (jumpDelay-- > 0) {
                moveForward = 0;
            } else {
                jumpDelay = rand.nextInt(320) + 640;
                moveForward = speed;
                isJumping = true;
                playSound("artifacts:entity.mimic.open", getSoundVolume(), getSoundPitch());
            }
        } else {
            moveForward = speed;
        }
    }

    private static float approach(float from, float to, float maxStep) {
        float diff = MathHelper.wrapAngleTo180_float(to - from);
        if (diff > maxStep) diff = maxStep;
        if (diff < -maxStep) diff = -maxStep;
        return from + diff;
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (worldObj.isRemote || attackCooldown > 0 || worldObj.difficultySetting == EnumDifficulty.PEACEFUL
            || !canEntityBeSeen(player)) {
            return;
        }
        AxisAlignedBB bb = player.boundingBox;
        double cx = (bb.minX + bb.maxX) / 2, cy = (bb.minY + bb.maxY) / 2 - height / 2, cz = (bb.minZ + bb.maxZ) / 2;
        if (getDistanceSq(cx, cy, cz) < 1 && player.attackEntityFrom(DamageSource.causeMobDamage(this),
            (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue())) {
            attackCooldown = 20;
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable()) return false;
        if (!worldObj.isRemote) {
            if (source.getEntity() instanceof EntityPlayer) setTarget((EntityPlayer) source.getEntity());
            if (ticksInAir <= 0 && source.isProjectile() && !source.isUnblockable()) {
                playSound("artifacts:entity.mimic.hurt", getSoundVolume(), getSoundPitch());
                return false;
            }
            if (onGround && rand.nextBoolean()) setDirection(rand.nextInt(4) * 90, true);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected String getLivingSound() {
        return null;
    }

    @Override
    protected String getHurtSound() {
        return "artifacts:entity.mimic.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "artifacts:entity.mimic.death";
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        ItemStack stack = ArtifactLoot.randomArtifact(rand);
        if (stack != null) entityDropItem(stack, 0.5F);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("ticksInAir", ticksInAir);
        tag.setBoolean("isDormant", isDormant());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        ticksInAir = tag.getInteger("ticksInAir");
        setDormant(tag.getBoolean("isDormant"));
        wantedYaw = rotationYaw;
    }
}
