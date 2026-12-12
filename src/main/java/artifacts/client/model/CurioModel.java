package artifacts.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;

/**
 * Worn artifact models, ported box for box from Artifacts 1.16 (HeadModel, NecklaceModel, ScarfModel, BeltModel,
 * HandsModel, LegsModel). Parts copy the pose of the matching player model part before rendering.
 */
public class CurioModel extends ModelBase {

    public enum Kind {
        SIMPLE,
        NECKLACE,
        BELT,
        GLOVE,
        SCARF
    }

    public final Kind kind;
    public ModelRenderer head, body, rightArm, leftArm, rightLeg, leftLeg;
    public ModelRenderer charm, cloak, cloud;
    public float charmX, charmZ, charmRotation;
    public ResourceLocation texture, glowTexture;
    public boolean translucent;

    private CurioModel(Kind kind, int textureWidth, int textureHeight) {
        this.kind = kind;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    private ModelRenderer part() {
        return new ModelRenderer(this);
    }

    public CurioModel texture(String path) {
        texture = new ResourceLocation("artifacts", "textures/entity/curio/" + path + ".png");
        return this;
    }

    public CurioModel glow(String path) {
        glowTexture = new ResourceLocation("artifacts", "textures/entity/curio/" + path + ".png");
        return this;
    }

    public CurioModel translucent() {
        translucent = true;
        return this;
    }

    // ------------------------------------------------------------------ head

    private static CurioModel head(int tw, int th) {
        CurioModel m = new CurioModel(Kind.SIMPLE, tw, th);
        m.head = m.part();
        m.head.setTextureOffset(0, 0).addBox(-4, -8, -4, 8, 8, 8, 0.5F);
        return m;
    }

    public static CurioModel drinkingHat() {
        CurioModel m = head(64, 32);
        ModelRenderer straws = m.part();
        straws.rotateAngleX = 45 * (float) Math.PI / 180;
        m.head.addChild(straws);
        m.head.setTextureOffset(32, 11).addBox(-4, -6, -8, 8, 1, 4);
        m.head.setTextureOffset(32, 0).addBox(4, -11, -1, 3, 6, 3);
        m.head.setTextureOffset(44, 0).addBox(-7, -11, -1, 3, 6, 3);
        straws.setTextureOffset(0, 16).addBox(5, -4, -3, 1, 1, 8);
        straws.setTextureOffset(18, 16).addBox(-6, -4, -3, 1, 1, 8);
        m.head.setTextureOffset(32, 9).addBox(-6, -1, -5, 12, 1, 1);
        return m.translucent();
    }

    public static CurioModel nightVisionGoggles() {
        CurioModel m = head(32, 32);
        m.head.setTextureOffset(0, 21).addBox(-4, -6, -5 + 0.05F, 8, 4, 1);
        m.head.setTextureOffset(0, 16).addBox(1.5F, -5, -8 + 0.05F, 2, 2, 3);
        m.head.setTextureOffset(10, 16).addBox(-3.5F, -5, -8 + 0.05F, 2, 2, 3);
        return m;
    }

    public static CurioModel snorkel() {
        CurioModel m = head(64, 32);
        ModelRenderer tube = m.part();
        tube.rotateAngleX = 45 * (float) Math.PI / 180;
        m.head.addChild(tube);
        m.head.setTextureOffset(32, 0).addBox(-2, -1.5F, -6, 8, 2, 2);
        tube.setTextureOffset(0, 16).addBox(4.01F, -5, -3, 2, 2, 12);
        return m.translucent();
    }

    public static CurioModel superstitiousHat() {
        CurioModel m = new CurioModel(Kind.SIMPLE, 64, 32);
        m.head = m.part();
        m.head.setTextureOffset(0, 0).addBox(-4, -16, -4, 8, 8, 8);
        m.head.setTextureOffset(0, 16).addBox(-5, -9, -5, 10, 1, 10);
        return m;
    }

    public static CurioModel villagerHat() {
        CurioModel m = head(32, 32);
        m.head.setTextureOffset(0, 16).addBox(-8, -5.125F, -8, 16, 0, 16);
        return m;
    }

    public static CurioModel whoopeeCushion() {
        CurioModel m = new CurioModel(Kind.SIMPLE, 32, 16);
        m.head = m.part();
        m.head.setTextureOffset(0, 0).addBox(-3, -10, -3, 6, 2, 6);
        m.head.setTextureOffset(0, 8).addBox(-2, -9.25F, 3, 4, 0, 4);
        return m;
    }

    // ------------------------------------------------------------------ necklace

    private static CurioModel necklace(boolean centered) {
        CurioModel m = new CurioModel(Kind.NECKLACE, 64, 48);
        m.body = m.part();
        if (centered) {
            m.body.setTextureOffset(0, 0).addBox(-17 / 2F, -1 / 2F, -9 / 2F, 17, 25, 9);
        } else {
            m.body.setTextureOffset(0, 0).addBox(-16 / 2F, -1 / 2F, -9 / 2F, 16, 25, 9);
        }
        return m.translucent();
    }

    public static CurioModel charmOfSinking() {
        CurioModel m = necklace(false);
        m.body.setTextureOffset(50, 0).addBox(-1, 3.5F, -5, 2, 4, 1);
        return m;
    }

    public static CurioModel crossNecklace() {
        CurioModel m = necklace(true);
        m.body.setTextureOffset(52, 0).addBox(-0.5F, 4.5F, -5, 1, 4, 1);
        m.body.setTextureOffset(56, 0).addBox(-1.5F, 5.5F, -5, 3, 1, 1);
        return m;
    }

    public static CurioModel panicNecklace() {
        CurioModel m = necklace(true);
        m.body.setTextureOffset(52, 0).addBox(-2.5F, 5.5F, -5, 2, 2, 1);
        m.body.setTextureOffset(58, 0).addBox(0.5F, 5.5F, -5, 2, 2, 1);
        m.body.setTextureOffset(52, 3).addBox(-1.5F, 6.5F, -5, 3, 2, 1);
        m.body.setTextureOffset(60, 4).addBox(-0.5F, 8.5F, -5, 1, 1, 1);
        return m;
    }

    public static CurioModel pendant() {
        CurioModel m = necklace(false);
        m.body.setTextureOffset(50, 0).addBox(-1, 4.5F, -5, 2, 2, 1);
        return m;
    }

    public static CurioModel scarf() {
        CurioModel m = new CurioModel(Kind.SCARF, 64, 32);
        m.head = m.part();
        m.head.setTextureOffset(0, 0).addBox(-4, -8, -4, 8, 8, 8, 0.5F);
        m.body = m.part();
        m.cloak = m.part();
        m.cloak.setRotationPoint(0, 0, 1.99F);
        m.body.addChild(m.cloak);
        m.body.setTextureOffset(0, 16).addBox(-6.01F, -2, -4, 12, 6, 8);
        m.cloak.setTextureOffset(32, 0).addBox(-5, 0, 0, 5, 12, 2);
        return m;
    }

    // ------------------------------------------------------------------ belt

    private static CurioModel belt(float x, float z, float rotation) {
        CurioModel m = new CurioModel(Kind.BELT, 32, 32);
        m.charmX = x;
        m.charmZ = z;
        m.charmRotation = rotation;
        m.body = m.part();
        m.body.setTextureOffset(0, 0).addBox(-4, 0, -2, 8, 12, 4, 0.5F);
        m.charm = m.part();
        m.body.addChild(m.charm);
        return m;
    }

    /** 1.16 BeltModel.setCharmPosition. */
    public void setCharmPosition(int slot) {
        float x = slot % 2 == 0 ? charmX : -charmX;
        float z = slot % 4 < 2 ? charmZ : -charmZ;
        charm.setRotationPoint(x, 9, z);
        float rotation = slot % 4 < 2 ? 0 : (float) -Math.PI;
        rotation += slot % 2 == 0 ^ slot % 4 >= 2 ? charmRotation : -charmRotation;
        charm.rotateAngleY = rotation;
    }

    public static CurioModel antidoteVessel() {
        CurioModel m = belt(4, -3, -0.5F);
        m.charm.setTextureOffset(0, 16).addBox(-2, 0, -2, 4, 6, 4);
        m.charm.setTextureOffset(0, 26).addBox(-1, -1, -1, 2, 1, 2);
        return m;
    }

    public static CurioModel cloudInABottle() {
        CurioModel m = belt(3, -3, -0.5F);
        m.charm.setTextureOffset(0, 16).addBox(-2, 0, -2, 4, 5, 4);
        m.charm.setTextureOffset(0, 25).addBox(-1, -1, -1, 2, 1, 2);
        m.cloud = new ModelRenderer(m, 8, 25);
        m.cloud.addBox(-1, 1.5F, -1, 2, 2, 2);
        m.charm.addChild(m.cloud);
        return m.translucent();
    }

    public static CurioModel crystalHeart() {
        CurioModel m = belt(2.5F, -3.01F, 0);
        m.charm.setTextureOffset(0, 16).addBox(-2.5F, 0, 0, 2, 3, 1);
        m.charm.setTextureOffset(6, 16).addBox(0.5F, 0, 0, 2, 3, 1);
        m.charm.setTextureOffset(0, 20).addBox(-0.5F, 1, 0, 1, 4, 1);
        m.charm.setTextureOffset(4, 20).addBox(-1.5F, 3, 0, 1, 1, 1);
        m.charm.setTextureOffset(8, 20).addBox(0.5F, 3, 0, 1, 1, 1);
        return m.translucent();
    }

    public static CurioModel obsidianSkull() {
        CurioModel m = belt(4.5F, -4, -0.5F);
        m.charm.setTextureOffset(0, 16).addBox(-2.5F, 0, 0, 5, 3, 4);
        m.charm.setTextureOffset(18, 16).addBox(-1.5F, 3, 0, 1, 1, 2);
        m.charm.setTextureOffset(18, 19).addBox(0.5F, 3, 0, 1, 1, 2);
        return m;
    }

    public static CurioModel universalAttractor() {
        CurioModel m = belt(2.5F, -3, 0);
        m.charm.setTextureOffset(0, 16).addBox(-2.5F, 0, 0, 5, 2, 1);
        m.charm.setTextureOffset(0, 19).addBox(-2.5F, 2, 0, 2, 4, 1);
        m.charm.setTextureOffset(6, 19).addBox(0.5F, 2, 0, 2, 4, 1);
        return m;
    }

    public static CurioModel heliumFlamingo() {
        CurioModel m = new CurioModel(Kind.SIMPLE, 64, 64);
        m.body = m.part();
        m.body.setTextureOffset(16, 36).addBox(-1, 1, -14, 2, 3, 5);
        m.body.setTextureOffset(0, 18).addBox(4, 9, -7, 4, 4, 14);
        m.body.setTextureOffset(0, 0).addBox(-8, 9, -7, 4, 4, 14);
        m.body.setTextureOffset(36, 0).addBox(-4, 9, 3, 8, 4, 4);
        m.body.setTextureOffset(36, 8).addBox(-4, 9, -7, 8, 4, 4);
        m.body.setTextureOffset(0, 36).addBox(-2, 1, -9, 4, 11, 4);
        return m;
    }

    // ------------------------------------------------------------------ hands

    private static CurioModel hands(int tw, int th) {
        CurioModel m = new CurioModel(Kind.GLOVE, tw, th);
        m.leftArm = m.part();
        m.rightArm = m.part();
        return m;
    }

    public static CurioModel claws() {
        CurioModel m = hands(32, 16);
        m.leftArm.setTextureOffset(0, 0).addBox(0, 10, -1.5F, 3, 5, 1);
        m.rightArm.setTextureOffset(8, 0).addBox(-3, 10, -1.5F, 3, 5, 1);
        m.leftArm.setTextureOffset(0, 6).addBox(0, 10, 0.5F, 3, 5, 1);
        m.rightArm.setTextureOffset(8, 6).addBox(-3, 10, 0.5F, 3, 5, 1);
        m.leftArm.setTextureOffset(16, 0).addBox(3, 10, -1.5F, 1, 4, 1);
        m.rightArm.setTextureOffset(20, 0).addBox(-4, 10, -1.5F, 1, 4, 1);
        m.leftArm.setTextureOffset(16, 6).addBox(3, 10, 0.5F, 1, 4, 1);
        m.rightArm.setTextureOffset(20, 6).addBox(-4, 10, 0.5F, 1, 4, 1);
        return m;
    }

    public static CurioModel glove() {
        return glove(32, 32);
    }

    private static CurioModel glove(int tw, int th) {
        CurioModel m = hands(tw, th);
        m.leftArm.setTextureOffset(0, 0).addBox(-1, -2, -2, 4, 12, 4, 0.5F);
        m.rightArm.setTextureOffset(16, 0).addBox(-3, -2, -2, 4, 12, 4, 0.5F);
        m.leftArm.setTextureOffset(0, 16).addBox(-1, -2, -2, 4, 12, 4, 0.75F);
        m.rightArm.setTextureOffset(16, 16).addBox(-3, -2, -2, 4, 12, 4, 0.75F);
        return m;
    }

    public static CurioModel goldenHook() {
        CurioModel m = glove(64, 32);
        m.leftArm.setTextureOffset(32, 0).addBox(-1.5F, 12, -0.5F, 5, 5, 1);
        m.rightArm.setTextureOffset(48, 0).addBox(-3.5F, 12, -0.5F, 5, 5, 1);
        m.leftArm.setTextureOffset(32, 6).addBox(0.5F, 10, -0.5F, 1, 2, 1);
        m.rightArm.setTextureOffset(48, 6).addBox(-1.5F, 10, -0.5F, 1, 2, 1);
        return m;
    }

    // ------------------------------------------------------------------ feet

    private static CurioModel legs(float delta, int tw, int th) {
        CurioModel m = new CurioModel(Kind.SIMPLE, tw, th);
        m.leftLeg = m.part();
        m.rightLeg = m.part();
        m.leftLeg.setTextureOffset(0, 0).addBox(-2, 0, -2, 4, 12, 4, delta);
        m.rightLeg.setTextureOffset(16, 0).addBox(-2, 0, -2, 4, 12, 4, delta);
        return m;
    }

    private static CurioModel sleevedLegs(float delta, int tw, int th) {
        CurioModel m = legs(delta, tw, th);
        m.leftLeg.setTextureOffset(0, 16).addBox(-2, 0, -2, 4, 12, 4, delta + 0.25F);
        m.rightLeg.setTextureOffset(16, 16).addBox(-2, 0, -2, 4, 12, 4, delta + 0.25F);
        return m;
    }

    public static CurioModel shoes(float delta) {
        CurioModel m = legs(delta, 32, 32);
        Box.add(m.leftLeg, 0, 16, -2, 12 - 3 + delta * 3 / 4, -3F - delta * 5 / 4, 4, 3, 1, delta, delta / 4,
            delta / 4);
        Box.add(m.rightLeg, 16, 16, -2, 12 - 3 + delta * 3 / 4, -3F - delta * 5 / 4, 4, 3, 1, delta, delta / 4,
            delta / 4);
        return m;
    }

    private static CurioModel slippers() {
        CurioModel m = sleevedLegs(0.51F, 64, 32);
        m.leftLeg.setTextureOffset(32, 0).addBox(-2.5F, 8.51F, -7.01F, 5, 4, 5);
        m.rightLeg.setTextureOffset(32, 16).addBox(-2.5F, 8.51F, -7, 5, 4, 5);
        return m;
    }

    public static CurioModel aquaDashers(float delta) {
        CurioModel m = shoes(delta);
        Box.add(m.leftLeg, 0, 16, 2 + delta, 0, -2 + 3 + delta * 3 / 2, 0, 12, 4, 0, delta, delta);
        Box.add(m.rightLeg, 16, 16, -2 - delta, 0, -2 + 3 + delta * 3 / 2, 0, 12, 4, 0, delta, delta);
        return m;
    }

    public static CurioModel bunnyHoppers() {
        CurioModel m = slippers();
        ModelRenderer ear1Left = new ModelRenderer(m, 52, 0);
        ModelRenderer ear1Right = new ModelRenderer(m, 52, 16);
        ModelRenderer ear2Left = new ModelRenderer(m, 58, 0);
        ModelRenderer ear2Right = new ModelRenderer(m, 58, 16);
        ear1Left.rotateAngleY = -0.2617994F;
        ear1Right.rotateAngleY = -0.2617994F;
        ear2Left.rotateAngleY = 0.2617994F;
        ear2Right.rotateAngleY = 0.2617994F;
        m.leftLeg.addChild(ear1Left);
        m.rightLeg.addChild(ear1Right);
        m.leftLeg.addChild(ear2Left);
        m.rightLeg.addChild(ear2Right);
        ear1Left.addBox(-3.15F, 3.51F, -3.01F, 2, 5, 1);
        ear1Right.addBox(-3.15F, 3.51F, -3, 2, 5, 1);
        ear2Left.addBox(1.15F, 3.51F, -3.01F, 2, 5, 1);
        ear2Right.addBox(1.15F, 3.51F, -3, 2, 5, 1);
        m.leftLeg.setTextureOffset(32, 9).addBox(-0.5F, 10, -7.5F, 1, 1, 1);
        m.rightLeg.setTextureOffset(32, 25).addBox(-0.5F, 10, -7.5F, 1, 1, 1);
        m.leftLeg.setTextureOffset(52, 6).addBox(-1, 9, 2, 2, 2, 2);
        m.rightLeg.setTextureOffset(52, 22).addBox(-1, 9, 2, 2, 2, 2);
        return m;
    }

    public static CurioModel flippers() {
        CurioModel m = legs(0.5F, 64, 64);
        m.leftLeg.setTextureOffset(0, 16).addBox(-2, 11.5F, -16, 9, 0, 20);
        m.rightLeg.setTextureOffset(0, 36).addBox(-7, 11.5F, -16, 9, 0, 20);
        return m;
    }

    public static CurioModel kittySlippers() {
        CurioModel m = slippers();
        m.leftLeg.setTextureOffset(32, 9).addBox(-2, 7.51F, -4, 1, 1, 2);
        m.rightLeg.setTextureOffset(32, 25).addBox(-2, 7.51F, -4, 1, 1, 2);
        m.leftLeg.setTextureOffset(38, 9).addBox(1, 7.51F, -4, 1, 1, 2);
        m.rightLeg.setTextureOffset(38, 25).addBox(1, 7.51F, -4, 1, 1, 2);
        m.leftLeg.setTextureOffset(44, 9).addBox(-1.5F, 10.51F, -8, 3, 2, 1);
        m.rightLeg.setTextureOffset(44, 25).addBox(-1.5F, 10.51F, -8, 3, 2, 1);
        return m;
    }

    public static CurioModel steadfastSpikes() {
        CurioModel m = sleevedLegs(0.5F, 64, 32);
        m.leftLeg.setTextureOffset(32, 0).addBox(-1.5F, 9, -7, 1, 3, 5);
        m.rightLeg.setTextureOffset(43, 0).addBox(-1.5F, 9, -7, 1, 3, 5);
        m.leftLeg.setTextureOffset(32, 8).addBox(0.5F, 9, -7, 1, 3, 5);
        m.rightLeg.setTextureOffset(43, 8).addBox(0.5F, 9, -7, 1, 3, 5);
        return m;
    }
}
