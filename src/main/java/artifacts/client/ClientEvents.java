package artifacts.client;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import artifacts.ModConfig;
import artifacts.common.Equipped;
import artifacts.common.ModItems;
import artifacts.common.Movement;
import artifacts.common.PlayerData;
import artifacts.network.MessageDoubleJump;
import artifacts.network.MessageFlight;
import artifacts.network.Network;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Client input for the Cloud in a Bottle and the Helium Flamingo, and the flamingo's air bar. */
public final class ClientEvents {

    public static final ClientEvents INSTANCE = new ClientEvents();

    private static final ResourceLocation ICONS = new ResourceLocation("artifacts", "textures/gui/icons.png");

    // cloud in a bottle
    private boolean canDoubleJump, hasReleasedJumpKey;
    // helium flamingo
    private boolean wasSprintKeyDown, wasSprintingOnGround, hasTouchedGround;

    private ClientEvents() {}

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null || player.movementInput == null || mc.isGamePaused()) return;
        if (event.phase == TickEvent.Phase.START) {
            flamingoInput(mc, player);
            return;
        }
        // cloud in a bottle (1.16 DoubleJumpHandler)
        if ((player.onGround || player.isOnLadder()) && !player.isInWater()) {
            hasReleasedJumpKey = false;
            canDoubleJump = true;
        } else if (!player.movementInput.jump) {
            hasReleasedJumpKey = true;
        } else if (!player.capabilities.isFlying && canDoubleJump && hasReleasedJumpKey) {
            canDoubleJump = false;
            if (Equipped.has(player, ModItems.cloudInABottle)) {
                Network.CHANNEL.sendToServer(new MessageDoubleJump());
                Network.doubleJump(player);
            }
        }
    }

    private void flamingoInput(Minecraft mc, EntityClientPlayerMP player) {
        PlayerData data = PlayerData.get(player);
        boolean sprintKey = mc.gameSettings.keyBindSprint.getIsKeyPressed();
        boolean sinking = Movement.isSinking(player);
        if (data.flying) {
            boolean equipped = Equipped.has(player, ModItems.heliumFlamingo);
            int max = ModConfig.flamingoMaxFlightTime;
            boolean inWater = player.isInWater();
            if (!equipped || max > 0 && data.flightTime > max || player.capabilities.isFlying
                || inWater && !sinking || (!inWater || sinking) && player.onGround) {
                data.stopFlying();
                Network.CHANNEL.sendToServer(new MessageFlight(false));
                hasTouchedGround = player.onGround;
                if (!player.onGround && !inWater) player.playSound("artifacts:generic.pop", 0.5F, 0.75F);
            }
        } else if (player.onGround) {
            hasTouchedGround = true;
        } else if (data.flightTime >= 0 && Equipped.has(player, ModItems.heliumFlamingo) && sprintKey
            && !wasSprintKeyDown && !wasSprintingOnGround && hasTouchedGround && (!player.isInWater() || sinking)
            && !player.capabilities.isFlying && player.ridingEntity == null) {
            data.flying = true;
            Network.CHANNEL.sendToServer(new MessageFlight(true));
            hasTouchedGround = false;
        }
        wasSprintKeyDown = sprintKey;
        if (!sprintKey) {
            wasSprintingOnGround = false;
        } else if (player.onGround) {
            wasSprintingOnGround = true;
        }
    }

    /** The helium flamingo's flight / recharge bar, drawn like the air bubbles. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.AIR) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || !Equipped.has(mc.thePlayer, ModItems.heliumFlamingo)) return;
        PlayerData data = PlayerData.get(mc.thePlayer);
        int time = Math.abs(data.flightTime);
        if (time == 0) return;
        int max = data.flightTime > 0 ? ModConfig.flamingoMaxFlightTime : ModConfig.flamingoRechargeTime;
        if (max <= 0) return;
        ScaledResolution res = event.resolution;
        int left = res.getScaledWidth() / 2 + 91;
        int top = res.getScaledHeight() - GuiIngameForge.right_height;
        float progress = 1 - time / (float) max;
        int full = MathHelper.ceiling_float_int((progress - 2F / max) * 10);
        int partial = MathHelper.ceiling_float_int(progress * 10) - full;
        mc.getTextureManager().bindTexture(ICONS);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1);
        for (int i = 0; i < full + partial; ++i) {
            Gui.func_146110_a(left - i * 8 - 9, top, i < full ? 0 : 9, 0, 9, 9, 32, 16);
        }
        GuiIngameForge.right_height += 10;
        GL11.glDisable(GL11.GL_BLEND);
        mc.getTextureManager().bindTexture(Gui.icons);
    }

    static boolean underwater(Minecraft mc) {
        return mc.thePlayer.isInsideOfMaterial(Material.water);
    }
}
