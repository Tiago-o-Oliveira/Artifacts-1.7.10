package artifacts.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class MessageFlight implements IMessage {

    private boolean flying;

    public MessageFlight() {}

    public MessageFlight(boolean flying) {
        this.flying = flying;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        flying = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(flying);
    }

    public static class Handler implements IMessageHandler<MessageFlight, IMessage> {

        @Override
        public IMessage onMessage(MessageFlight message, MessageContext ctx) {
            Network.setFlying(ctx.getServerHandler().playerEntity, message.flying);
            return null;
        }
    }
}
