package artifacts;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.MinecraftForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import artifacts.common.ArtifactEffects;
import artifacts.common.ModItems;
import artifacts.common.SlotGroup;
import artifacts.entity.EntityMimic;
import artifacts.loot.ArtifactLoot;
import artifacts.network.Network;
import artifacts.world.CampsiteGenerator;
import baubles.api.expanded.BaubleExpandedSlots;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.ReflectionHelper;

@Mod(
    modid = Artifacts.MODID,
    name = "Artifacts",
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:Baubles;after:etfuturum;after:lootr;after:TwilightForest;after:Thaumcraft;after:witchery")
public class Artifacts {

    public static final String MODID = "artifacts";
    public static final Logger LOG = LogManager.getLogger("Artifacts");

    @Mod.Instance(MODID)
    public static Artifacts instance;

    @SidedProxy(clientSide = "artifacts.client.ClientProxy", serverSide = "artifacts.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.load(event.getSuggestedConfigurationFile());

        // Baubles Expanded slot types must be registered and assigned during pre-initialization
        Set<String> done = new LinkedHashSet<>();
        for (SlotGroup group : SlotGroup.values()) {
            String type = group.type();
            if (!BaubleExpandedSlots.tryRegisterType(type)) {
                LOG.warn("Could not register Baubles slot type '{}'", type);
                continue;
            }
            int min = 0;
            for (SlotGroup g : SlotGroup.values()) if (g.type().equals(type)) min = Math.max(min, g.minimumSlots());
            if (done.add(type) && min > 0 && !BaubleExpandedSlots.tryAssignSlotsUpToMinimum(type, min)) {
                LOG.warn("Could not assign {} Baubles slot(s) of type '{}'", min, type);
            }
        }

        ModItems.register();
        artifacts.twilight.TwilightArtifacts.register();
        artifacts.boss.BossArtifacts.register();
        EntityRegistry.registerModEntity(EntityMimic.class, "mimic", 0, this, 64, 3, true);
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Network.register();
        MinecraftForge.EVENT_BUS.register(ArtifactEffects.INSTANCE);
        FMLCommonHandler.instance().bus().register(ArtifactEffects.INSTANCE);
        if (artifacts.boss.BossDrops.any()) MinecraftForge.EVENT_BUS.register(artifacts.boss.BossDrops.INSTANCE);
        if (artifacts.boss.BossArtifacts.thaumcraft() || artifacts.boss.BossArtifacts.witchery()) {
            MinecraftForge.EVENT_BUS.register(artifacts.boss.BossEffects.INSTANCE);
            FMLCommonHandler.instance().bus().register(artifacts.boss.BossEffects.INSTANCE);
        }
        if (artifacts.twilight.TwilightArtifacts.active()) {
            MinecraftForge.EVENT_BUS.register(artifacts.twilight.TwilightEffects.INSTANCE);
            FMLCommonHandler.instance().bus().register(artifacts.twilight.TwilightEffects.INSTANCE);
        }
        artifacts.world.CampsiteLoot.registerCategory();
        GameRegistry.registerWorldGenerator(new CampsiteGenerator(), 0);
        proxy.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ArtifactLoot.loadInjections();
        if (ModConfig.injectVanillaNetherFortress) {
            try {
                Class<?> piece = Class.forName("net.minecraft.world.gen.structure.StructureNetherBridgePieces$Piece");
                Field f = ReflectionHelper.findField(piece, "field_111019_a");
                ArtifactLoot.setNetherFortressItems((WeightedRandomChestContent[]) f.get(null));
            } catch (Throwable t) {
                LOG.warn("Could not find the nether fortress chest loot; artifacts won't be added to it", t);
            }
        }
        if (ModConfig.thaumcraftAspects && Loader.isModLoaded("Thaumcraft")) {
            artifacts.compat.ThaumcraftAspects.register();
        }
        proxy.postInit();
    }
}
