package artifacts.network;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.stats.StatList;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.ForgeHooks;

import artifacts.ModConfig;
import artifacts.common.Equipped;
import artifacts.common.ModItems;
import artifacts.common.PlayerData;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

public final class Network {

    private Network() {}

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("artifacts");

    public static void register() {
        CHANNEL.registerMessage(MessageDoubleJump.Handler.class, MessageDoubleJump.class, 0, Side.SERVER);
        CHANNEL.registerMessage(MessageFlight.Handler.class, MessageFlight.class, 1, Side.SERVER);
    }

    /** Cloud in a Bottle jump. Runs on the client (motion) and on the server (effects). */
    public static void doubleJump(EntityPlayer player) {
        player.fallDistance = 0;
        double up = 0.5;
        if (player.isPotionActive(Potion.jump)) {
            up += 0.1 * (player.getActivePotionEffect(Potion.jump).getAmplifier() + 1);
        }
        boolean sprinting = player.isSprinting();
        if (sprinting) up *= ModConfig.cloudSprintJumpHeightMultiplier;
        double forward = sprinting ? ModConfig.cloudSprintJumpDistanceMultiplier : 0;
        float dir = player.rotationYaw * (float) Math.PI / 180F;
        player.motionX += -MathHelper.sin(dir) * forward;
        player.motionY = up;
        player.motionZ += MathHelper.cos(dir) * forward;
        player.isAirBorne = true;
        ForgeHooks.onLivingJump(player);
        if (player instanceof EntityPlayerMP) {
            player.addStat(StatList.jumpStat, 1);
            player.addExhaustion(sprinting ? 0.8F : 0.2F);
            boolean fart = Equipped.wears(player, ModItems.whoopeeCushion);
            player.worldObj.playSoundAtEntity(player,
                fart ? "artifacts:item.whoopee_cushion.fart" : "step.cloth", 1,
                0.9F + player.getRNG().nextFloat() * 0.2F);
            Equipped.damage(player, ModItems.cloudInABottle);
        }
    }

    /** Server side of starting/stopping the helium flamingo flight. */
    public static void setFlying(EntityPlayerMP player, boolean flying) {
        PlayerData data = PlayerData.get(player);
        if (flying) {
            if (Equipped.has(player, ModItems.heliumFlamingo) && data.flightTime >= 0) data.flying = true;
        } else if (data.flying) {
            data.stopFlying();
            if (!player.onGround && !player.isInWater()) {
                player.worldObj.playSoundAtEntity(player, "artifacts:generic.pop", 0.5F, 0.75F);
            }
        }
    }
}
