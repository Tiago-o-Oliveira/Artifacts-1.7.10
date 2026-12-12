package artifacts;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class CommonProxy {

    public void preInit() {}

    public void init() {}

    public void postInit() {}

    /** The player controlled by this client (movement artifacts are simulated client side). */
    public boolean isLocalPlayer(EntityPlayer player) {
        return false;
    }

    public World clientWorld() {
        return null;
    }
}
