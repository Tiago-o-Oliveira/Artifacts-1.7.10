package artifacts.common;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import artifacts.Artifacts;
import artifacts.ModConfig;
import artifacts.item.ItemUmbrella;

/**
 * Movement artifacts. 1.16 used Expandability's swim/fluid-collision events; here the same effects are emulated
 * before the player moves (and, for flight/sinking, by the EntityLivingBase mixin choosing water or land physics).
 */
public final class Movement {

    private Movement() {}

    /** Runs at the start of every living update, before jumping and moving. */
    public static void preMove(EntityPlayer player) {
        umbrella(player);
        if (!Artifacts.proxy.isLocalPlayer(player)) {
            if (!player.worldObj.isRemote) aquaDashersServer(player);
            return;
        }
        PlayerData data = PlayerData.get(player);
        aquaDashers(player, data);

        if (data.flying) {
            // helium flamingo: water physics in the air (see MixinEntityLivingBase); add thrust along the look vector
            if (player.moveForward > 0) {
                Vec3 look = player.getLookVec();
                float thrust = 0.02F + (player.isSprinting() ? 0.02F : 0);
                player.moveFlying(player.moveStrafing, player.moveForward, thrust);
                player.motionY += look.yCoord * 0.03 * player.moveForward;
            }
        } else if (ModConfig.flippersSwimSpeedBonus > 0 && Equipped.has(player, ModItems.flippers) && player.isInWater()
            && !isSinking(player)) {
            player.moveFlying(player.moveStrafing, player.moveForward, 0.02F * (float) ModConfig.flippersSwimSpeedBonus);
            if (player.moveForward > 0 && player.isSprinting()) {
                player.motionY += player.getLookVec().yCoord * 0.02 * ModConfig.flippersSwimSpeedBonus;
            }
        }
    }

    /** Whether water physics are replaced: true = force water physics, false = force land physics, null = vanilla. */
    public static Boolean waterOverride(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer) || !entity.worldObj.isRemote) return null;
        EntityPlayer player = (EntityPlayer) entity;
        if (!Artifacts.proxy.isLocalPlayer(player)) return null;
        PlayerData data = PlayerData.get(player);
        if (data.flying && !player.capabilities.isFlying) return Boolean.TRUE;
        if (isSinking(player) && !player.capabilities.isFlying) return Boolean.FALSE;
        return null;
    }

    public static boolean isSinking(EntityPlayer player) {
        return Equipped.has(player, ModItems.charmOfSinking);
    }

    // ------------------------------------------------------------------ umbrella

    public static boolean isHoldingUmbrellaUpright(EntityLivingBase entity) {
        ItemStack held = entity.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemUmbrella)) return false;
        return !(entity instanceof EntityPlayer && ((EntityPlayer) entity).isUsingItem());
    }

    private static void umbrella(EntityLivingBase entity) {
        if (ModItems.umbrella.isCosmetic() || entity.onGround) return;
        if (entity.isInWater() && !(entity instanceof EntityPlayer && isSinking((EntityPlayer) entity))) return;
        ItemStack held = entity.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemUmbrella)) return;
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (player.capabilities.isFlying) return;
            if (player.isUsingItem() && held.getItemUseAction() == EnumAction.block) return;
        }
        // fall distance is tracked on the server, motion is simulated by the client for players
        entity.fallDistance = 0;
        boolean simulates = entity instanceof EntityPlayer ? Artifacts.proxy.isLocalPlayer((EntityPlayer) entity)
            : !entity.worldObj.isRemote;
        if (simulates && entity.motionY < 0) {
            // 1.16 lowers gravity from 0.08 to 0.01; gravity is applied after moving, so pre-compensate it
            entity.motionY += 0.07;
        }
    }

    // ------------------------------------------------------------------ aqua dashers

    private static boolean canDash(EntityPlayer player, PlayerData data) {
        return Equipped.has(player, ModItems.aquaDashers) && player.isSprinting() && player.fallDistance < 6
            && !player.isUsingItem() && !player.isSneaking() && !data.wet && !data.flying;
    }

    /** Height of the fluid surface under the player's feet, or NaN if there is none. */
    private static double surfaceBelow(EntityPlayer player) {
        int x = MathHelper.floor_double(player.posX), z = MathHelper.floor_double(player.posZ);
        double feet = player.boundingBox.minY;
        int y = MathHelper.floor_double(feet - 0.2);
        Block block = player.worldObj.getBlock(x, y, z);
        Material m = block.getMaterial();
        if (!m.isLiquid()) return Double.NaN;
        if (player.worldObj.getBlock(x, y + 1, z).getMaterial().isLiquid()) return Double.NaN;
        int meta = player.worldObj.getBlockMetadata(x, y, z);
        double surface = y + 1;
        if (block instanceof BlockLiquid) surface -= BlockLiquid.getLiquidHeightPercent(meta);
        return surface;
    }

    public static boolean isSprintingOnFluid(EntityPlayer player) {
        return canDash(player, PlayerData.get(player)) && !Double.isNaN(surfaceBelow(player));
    }

    private static void aquaDashers(EntityPlayer player, PlayerData data) {
        if (!canDash(player, data) || player.motionY > 0) return;
        double surface = surfaceBelow(player);
        if (Double.isNaN(surface)) return;
        double feet = player.boundingBox.minY;
        if (feet < surface - 0.4 || feet > surface + 0.6) return;
        if (feet < surface) {
            player.setPosition(player.posX, player.posY + (surface - feet), player.posZ);
        }
        if (feet <= surface + 0.05) {
            player.motionY = 0;
            player.onGround = true;
            player.fallDistance = 0;
        }
    }

    private static void aquaDashersServer(EntityPlayer player) {
        if (player.ticksExisted % 10 != 0 || !isSprintingOnFluid(player)) return;
        int x = MathHelper.floor_double(player.posX), z = MathHelper.floor_double(player.posZ);
        int y = MathHelper.floor_double(player.boundingBox.minY - 0.2);
        if (player.worldObj.getBlock(x, y, z).getMaterial() == Material.lava && !player.isImmuneToFire()) {
            player.attackEntityFrom(DamageSource.inFire, 1);
        }
    }
}
