package org.figuramc.figura.server.packets.handlers.c2s;

import org.figuramc.figura.server.FiguraServer;
import org.figuramc.figura.server.FiguraUser;
import org.figuramc.figura.server.dimensions.DimensionsStatus;
import org.figuramc.figura.server.dimensions.FiguraDimensions;
import org.figuramc.figura.server.packets.c2s.C2SSetDimensionsPacket;
import org.figuramc.figura.server.packets.s2c.S2CDimensionsRejectedPacket;
import org.figuramc.figura.server.utils.IFriendlyByteBuf;

public class C2SSetDimensionsPacketHandler extends AuthorizedC2SPacketHandler<C2SSetDimensionsPacket> {
    public C2SSetDimensionsPacketHandler(FiguraServer parent) {
        super(parent);
    }

    /**
     * Runs on the network thread: it only validates and queues the request. The server tick applies it
     * (see {@link FiguraServer#tick()}), on the main thread and at most once per cooldown.
     */
    @Override
    protected void handle(FiguraUser sender, C2SSetDimensionsPacket packet) {
        FiguraDimensions dimensions = packet.dimensions().sanitized();
        if (dimensions == null) {
            sender.sendPacket(new S2CDimensionsRejectedPacket(DimensionsStatus.INVALID));
            return;
        }
        sender.requestDimensions(dimensions);
    }

    @Override
    public C2SSetDimensionsPacket serialize(IFriendlyByteBuf byteBuf) {
        return new C2SSetDimensionsPacket(byteBuf);
    }
}
