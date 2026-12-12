package artifacts.common;

import artifacts.ModConfig;
import baubles.api.BaubleType;

/** The 1.16 Curios slot groups, mapped to Baubles Expanded slot types from the config. */
public enum SlotGroup {

    HEAD(BaubleType.AMULET),
    NECKLACE(BaubleType.AMULET),
    BELT(BaubleType.BELT),
    HANDS(BaubleType.RING),
    FEET(BaubleType.BELT),
    CURIO(BaubleType.RING);

    /** Fallback for code that only understands the classic three slot kinds. */
    public final BaubleType legacy;

    SlotGroup(BaubleType legacy) {
        this.legacy = legacy;
    }

    public String type() {
        switch (this) {
            case HEAD:
                return ModConfig.typeHead;
            case NECKLACE:
                return ModConfig.typeNecklace;
            case BELT:
                return ModConfig.typeBelt;
            case HANDS:
                return ModConfig.typeHands;
            case FEET:
                return ModConfig.typeFeet;
            default:
                return ModConfig.typeCurio;
        }
    }

    public int minimumSlots() {
        switch (this) {
            case HEAD:
                return ModConfig.slotsHead;
            case NECKLACE:
                return ModConfig.slotsNecklace;
            case BELT:
                return ModConfig.slotsBelt;
            case HANDS:
                return ModConfig.slotsHands;
            case FEET:
                return ModConfig.slotsFeet;
            default:
                return ModConfig.slotsCharm;
        }
    }
}
