package artifacts.client;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;

import artifacts.ModConfig;
import artifacts.client.model.CurioModel;
import artifacts.common.Equipped;
import artifacts.common.ModItems;
import artifacts.common.SlotGroup;
import artifacts.item.ItemBaubleArtifact;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Draws worn artifacts on players (1.16 CurioRenderers). */
public final class WornArtifactRenderer {

    public static final WornArtifactRenderer INSTANCE = new WornArtifactRenderer();

    private static final Map<Item, CurioModel> MODELS = new HashMap<>();

    private WornArtifactRenderer() {}

    public static void setup() {
        MODELS.put(ModItems.drinkingHatPlastic, CurioModel.drinkingHat().texture("drinking_hat/plastic_drinking_hat"));
        MODELS.put(ModItems.drinkingHatNovelty, CurioModel.drinkingHat().texture("drinking_hat/novelty_drinking_hat"));
        MODELS.put(ModItems.snorkel, CurioModel.snorkel().texture("snorkel"));
        MODELS.put(ModItems.nightVisionGoggles, CurioModel.nightVisionGoggles()
            .texture("night_vision_goggles/night_vision_goggles").glow("night_vision_goggles/night_vision_goggles_glow"));
        MODELS.put(ModItems.superstitiousHat, CurioModel.superstitiousHat().texture("superstitious_hat"));
        MODELS.put(ModItems.villagerHat, CurioModel.villagerHat().texture("villager_hat"));

        MODELS.put(ModItems.luckyScarf, CurioModel.scarf().texture("scarf/lucky_scarf"));
        MODELS.put(ModItems.scarfOfInvisibility, CurioModel.scarf().texture("scarf/scarf_of_invisibility").translucent());
        MODELS.put(ModItems.crossNecklace, CurioModel.crossNecklace().texture("cross_necklace"));
        MODELS.put(ModItems.panicNecklace, CurioModel.panicNecklace().texture("panic_necklace"));
        MODELS.put(ModItems.shockPendant, CurioModel.pendant().texture("pendant/shock_pendant"));
        MODELS.put(ModItems.flamePendant, CurioModel.pendant().texture("pendant/flame_pendant"));
        MODELS.put(ModItems.thornPendant, CurioModel.pendant().texture("pendant/thorn_pendant"));
        MODELS.put(ModItems.charmOfSinking, CurioModel.charmOfSinking().texture("charm_of_sinking"));

        MODELS.put(ModItems.cloudInABottle, CurioModel.cloudInABottle().texture("cloud_in_a_bottle"));
        MODELS.put(ModItems.obsidianSkull, CurioModel.obsidianSkull().texture("obsidian_skull"));
        MODELS.put(ModItems.antidoteVessel, CurioModel.antidoteVessel().texture("antidote_vessel"));
        MODELS.put(ModItems.universalAttractor, CurioModel.universalAttractor().texture("universal_attractor"));
        MODELS.put(ModItems.crystalHeart, CurioModel.crystalHeart().texture("crystal_heart"));
        MODELS.put(ModItems.heliumFlamingo, CurioModel.heliumFlamingo().texture("helium_flamingo"));

        MODELS.put(ModItems.diggingClaws, CurioModel.claws().texture("claws/digging_claws"));
        MODELS.put(ModItems.feralClaws, CurioModel.claws().texture("claws/feral_claws"));
        MODELS.put(ModItems.powerGlove, CurioModel.glove().texture("glove/power_glove/power_glove_default"));
        MODELS.put(ModItems.fireGauntlet, CurioModel.glove().texture("glove/fire_gauntlet/fire_gauntlet_default")
            .glow("glove/fire_gauntlet/fire_gauntlet_default_glow"));
        MODELS.put(ModItems.pocketPiston, CurioModel.glove().texture("glove/pocket_piston/pocket_piston_default"));
        MODELS.put(ModItems.vampiricGlove, CurioModel.glove().texture("glove/vampiric_glove/vampiric_glove_default"));
        MODELS.put(ModItems.goldenHook, CurioModel.goldenHook().texture("golden_hook/golden_hook_default"));

        MODELS.put(ModItems.aquaDashers, CurioModel.aquaDashers(1.25F).texture("aqua_dashers"));
        MODELS.put(ModItems.bunnyHoppers, CurioModel.bunnyHoppers().texture("bunny_hoppers"));
        MODELS.put(ModItems.kittySlippers, CurioModel.kittySlippers().texture("kitty_slippers"));
        MODELS.put(ModItems.runningShoes, CurioModel.shoes(0.5F).texture("running_shoes"));
        MODELS.put(ModItems.steadfastSpikes, CurioModel.steadfastSpikes().texture("steadfast_spikes"));
        MODELS.put(ModItems.flippers, CurioModel.flippers().texture("flippers"));

        MODELS.put(ModItems.whoopeeCushion, CurioModel.whoopeeCushion().texture("whoopee_cushion"));
    }

    @SubscribeEvent
    public void onRenderSpecials(RenderPlayerEvent.Specials.Post event) {
        if (!ModConfig.renderWornArtifacts) return;
        EntityPlayer player = event.entityPlayer;
        IInventory inv = Equipped.inventory(player);
        if (inv == null) return;
        ModelBiped main = event.renderer.modelBipedMain;
        Map<SlotGroup, Integer> counters = new EnumMap<>(SlotGroup.class);
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null || !(stack.getItem() instanceof ItemBaubleArtifact)) continue;
            ItemBaubleArtifact item = (ItemBaubleArtifact) stack.getItem();
            CurioModel model = MODELS.get(item);
            if (model == null) continue;
            Integer n = counters.get(item.group);
            int index = n == null ? 0 : n;
            counters.put(item.group, index + 1);
            render(model, main, player, index, event.partialRenderTick);
        }
    }

    private static void copy(ModelRenderer from, ModelRenderer to) {
        if (to == null) return;
        to.rotationPointX = from.rotationPointX;
        to.rotationPointY = from.rotationPointY;
        to.rotationPointZ = from.rotationPointZ;
        to.rotateAngleX = from.rotateAngleX;
        to.rotateAngleY = from.rotateAngleY;
        to.rotateAngleZ = from.rotateAngleZ;
    }

    private static void render(CurioModel model, ModelBiped main, EntityPlayer player, int index, float partialTicks) {
        copy(main.bipedHead, model.head);
        copy(main.bipedBody, model.body);
        copy(main.bipedRightArm, model.rightArm);
        copy(main.bipedLeftArm, model.leftArm);
        copy(main.bipedRightLeg, model.rightLeg);
        copy(main.bipedLeftLeg, model.leftLeg);

        if (model.kind == CurioModel.Kind.BELT) {
            model.setCharmPosition(index);
            if (model.cloud != null) {
                float age = player.ticksExisted + partialTicks;
                model.cloud.rotateAngleY = age / 50;
                model.cloud.rotationPointY = MathHelper.cos(age / 30) / 2;
            }
        } else if (model.kind == CurioModel.Kind.SCARF) {
            setupCloak(model, player, partialTicks);
        }

        boolean right = index % 2 == 0;
        draw(model, model.texture, right, false);
        if (model.glowTexture != null) draw(model, model.glowTexture, right, true);
    }

    private static void draw(CurioModel model, net.minecraft.util.ResourceLocation texture, boolean rightHand,
        boolean glow) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        GL11.glPushMatrix();
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        boolean blend = model.translucent || glow;
        if (blend) {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        }
        float bx = OpenGlHelper.lastBrightnessX, by = OpenGlHelper.lastBrightnessY;
        if (glow) {
            GL11.glDisable(GL11.GL_LIGHTING);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
        }
        float s = 0.0625F;
        switch (model.kind) {
            case NECKLACE:
                GL11.glScalef(0.5F, 0.5F, 0.5F);
                model.body.render(s);
                break;
            case GLOVE:
                (rightHand ? model.rightArm : model.leftArm).render(s);
                break;
            default:
                if (model.head != null) model.head.render(s);
                if (model.body != null) model.body.render(s);
                if (model.rightArm != null) model.rightArm.render(s);
                if (model.leftArm != null) model.leftArm.render(s);
                if (model.rightLeg != null) model.rightLeg.render(s);
                if (model.leftLeg != null) model.leftLeg.render(s);
        }
        if (glow) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, bx, by);
            GL11.glEnable(GL11.GL_LIGHTING);
        }
        if (blend) GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    private static double lerp(float t, double a, double b) {
        return a + (b - a) * t;
    }

    /** 1.16 ScarfModel.prepareMobModel: the dangling end of the scarf swings like a cape. */
    private static void setupCloak(CurioModel model, EntityPlayer p, float pt) {
        double x = lerp(pt, p.field_71091_bM, p.field_71094_bP) - lerp(pt, p.prevPosX, p.posX);
        double y = lerp(pt, p.field_71096_bN, p.field_71095_bQ) - lerp(pt, p.prevPosY, p.posY);
        double z = lerp(pt, p.field_71097_bO, p.field_71085_bR) - lerp(pt, p.prevPosZ, p.posZ);
        float f = (float) lerp(pt, p.prevRenderYawOffset, p.renderYawOffset);
        double d3 = MathHelper.sin(f * (float) Math.PI / 180);
        double d4 = -MathHelper.cos(f * (float) Math.PI / 180);
        float f1 = MathHelper.clamp_float((float) y * 10, -6, 32);
        float f2 = MathHelper.clamp_float((float) (x * d3 + z * d4) * 100, 0, 150);
        float f4 = (float) lerp(pt, p.prevCameraYaw, p.cameraYaw);
        f1 += MathHelper.sin((float) lerp(pt, p.prevDistanceWalkedModified, p.distanceWalkedModified) * 6) * 32 * f4;
        model.cloak.rotateAngleX = (6 + f2 / 2 + f1) / 180 * (float) Math.PI;
    }

    /** Called after the vanilla first person arm (always the right arm in 1.7.10). */
    public static void renderFirstPersonGlove(RenderPlayer renderer, EntityPlayer player) {
        if (!ModConfig.showFirstPersonGloves || !ModConfig.renderWornArtifacts) return;
        IInventory inv = Equipped.inventory(player);
        if (inv == null) return;
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack == null || !(stack.getItem() instanceof ItemBaubleArtifact)) continue;
            ItemBaubleArtifact item = (ItemBaubleArtifact) stack.getItem();
            if (item.group != SlotGroup.HANDS) continue;
            CurioModel model = MODELS.get(item);
            if (model == null || model.rightArm == null) return;
            copy(renderer.modelBipedMain.bipedRightArm, model.rightArm);
            draw(model, model.texture, true, false);
            if (model.glowTexture != null) draw(model, model.glowTexture, true, true);
            return; // only the first hand artifact is worn on the main (right) hand
        }
    }
}
