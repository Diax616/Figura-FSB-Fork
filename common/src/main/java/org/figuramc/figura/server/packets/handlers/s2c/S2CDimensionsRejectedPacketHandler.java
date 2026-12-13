package org.figuramc.figura.server.packets.handlers.s2c;

import org.figuramc.figura.backend2.FSB;
import org.figuramc.figura.server.packets.s2c.S2CDimensionsRejectedPacket;
import org.figuramc.figura.server.utils.IFriendlyByteBuf;

public class S2CDimensionsRejectedPacketHandler extends ConnectedPacketHandler<S2CDimensionsRejectedPacket> {
    @Override
    protected void handlePacket(S2CDimensionsRejectedPacket packet) {
        FSB.instance().handleDimensionsRejected(packet.status());
    }

    @Override
    public S2CDimensionsRejectedPacket serialize(IFriendlyByteBuf byteBuf) {
        return new S2CDimensionsRejectedPacket(byteBuf);
    }
}
