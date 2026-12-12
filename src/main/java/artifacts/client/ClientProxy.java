package artifacts.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import artifacts.CommonProxy;
import artifacts.common.ModItems;
import artifacts.entity.EntityMimic;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;

public class ClientProxy extends CommonProxy {

    @Override
    public void init() {
        RenderingRegistry.registerEntityRenderingHandler(EntityMimic.class, new RenderMimic());
        MinecraftForgeClient.registerItemRenderer(ModItems.umbrella, new UmbrellaRenderer());
        WornArtifactRenderer.setup();
        MinecraftForge.EVENT_BUS.register(WornArtifactRenderer.INSTANCE);
        MinecraftForge.EVENT_BUS.register(ClientEvents.INSTANCE);
        FMLCommonHandler.instance().bus().register(ClientEvents.INSTANCE);
    }

    @Override
    public boolean isLocalPlayer(EntityPlayer player) {
        return player != null && player.worldObj.isRemote && player == Minecraft.getMinecraft().thePlayer;
    }

    @Override
    public World clientWorld() {
        return Minecraft.getMinecraft().theWorld;
    }
}
