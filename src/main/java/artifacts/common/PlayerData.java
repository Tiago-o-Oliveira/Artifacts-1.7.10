package artifacts.common;

import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;
import net.minecraftforge.common.IExtendedEntityProperties;

import artifacts.ModConfig;

/** Per-player state: golden hook kill tracker, obsidian skull cooldown and helium flamingo / water state. */
public class PlayerData implements IExtendedEntityProperties {

    public static final String KEY = "artifacts";

    /** Most recent kills (entity names), newest last. */
    public final Deque<String> kills = new ArrayDeque<>();
    public long obsidianSkullCooldownEnd;

    // helium flamingo ("swimming" in the air)
    public boolean flying;
    /** Positive while flying (ticks used), negative while recharging. */
    public int flightTime;
    // aqua dashers: touched a fluid since last standing on the ground
    public boolean wet;

    public static PlayerData get(EntityPlayer player) {
        PlayerData d = (PlayerData) player.getExtendedProperties(KEY);
        if (d == null) {
            d = new PlayerData();
            player.registerExtendedProperties(KEY, d);
        }
        return d;
    }

    public void addKill(String type) {
        kills.addLast(type);
        while (kills.size() > ModConfig.goldenHookTrackedEntities) kills.removeFirst();
    }

    public double killRatio(String type) {
        int n = 0;
        for (String k : kills) if (k.equals(type)) n++;
        return n / (double) ModConfig.goldenHookTrackedEntities;
    }

    /** Ends flight the way 1.16 does: the time already used turns into recharge time. */
    public void stopFlying() {
        if (flying) {
            int max = ModConfig.flamingoMaxFlightTime;
            flightTime = max > 0 ? (int) (-ModConfig.flamingoRechargeTime * flightTime / (float) max) : 0;
        }
        flying = false;
    }

    @Override
    public void saveNBTData(NBTTagCompound root) {
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        for (String k : kills) list.appendTag(new NBTTagString(k));
        tag.setTag("Kills", list);
        tag.setLong("SkullCooldown", obsidianSkullCooldownEnd);
        tag.setInteger("FlightTime", flightTime);
        root.setTag(KEY, tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound root) {
        NBTTagCompound tag = root.getCompoundTag(KEY);
        kills.clear();
        NBTTagList list = tag.getTagList("Kills", 8);
        for (int i = 0; i < list.tagCount(); i++) addKill(list.getStringTagAt(i));
        obsidianSkullCooldownEnd = tag.getLong("SkullCooldown");
        flightTime = Math.min(0, tag.getInteger("FlightTime"));
    }

    @Override
    public void init(Entity entity, World world) {}

    public void copyFrom(PlayerData other) {
        kills.clear();
        kills.addAll(other.kills);
        obsidianSkullCooldownEnd = other.obsidianSkullCooldownEnd;
    }
}
