package org.figuramc.figura.server.packets.handlers.s2c;

import org.figuramc.figura.backend2.FSB;
import org.figuramc.figura.server.packets.s2c.S2CDimensionsPacket;
import org.figuramc.figura.server.utils.IFriendlyByteBuf;

public class S2CDimensionsPacketHandler extends ConnectedPacketHandler<S2CDimensionsPacket> {
    @Override
    protected void handlePacket(S2CDimensionsPacket packet) {
        FSB.instance().handleDimensions(packet.target(), packet.dimensions());
    }

    @Override
    public S2CDimensionsPacket serialize(IFriendlyByteBuf byteBuf) {
        return new S2CDimensionsPacket(byteBuf);
    }
}
