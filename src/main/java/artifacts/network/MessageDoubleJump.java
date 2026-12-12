package artifacts.network;

import net.minecraft.entity.player.EntityPlayerMP;

import artifacts.common.Equipped;
import artifacts.common.ModItems;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class MessageDoubleJump implements IMessage {

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<MessageDoubleJump, IMessage> {

        @Override
        public IMessage onMessage(MessageDoubleJump message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (Equipped.has(player, ModItems.cloudInABottle)) Network.doubleJump(player);
            return null;
        }
    }
}
