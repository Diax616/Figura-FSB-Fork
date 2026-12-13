package org.figuramc.figura.server.packets.s2c;

import org.figuramc.figura.server.dimensions.DimensionsStatus;
import org.figuramc.figura.server.packets.Packet;
import org.figuramc.figura.server.utils.IFriendlyByteBuf;
import org.figuramc.figura.server.utils.Identifier;

/**
 * Tells a user that its last dimensions request was not applied, and why.
 */
public class S2CDimensionsRejectedPacket implements Packet {
    public static final Identifier PACKET_ID = new Identifier("figura", "s2c/dimensions/rejected");

    private final DimensionsStatus status;

    public S2CDimensionsRejectedPacket(DimensionsStatus status) {
        this.status = status;
    }

    public S2CDimensionsRejectedPacket(IFriendlyByteBuf buf) {
        status = DimensionsStatus.byId(buf.readByte() & 0xFF);
    }

    @Override
    public void write(IFriendlyByteBuf buf) {
        buf.writeByte(status.ordinal());
    }

    @Override
    public Identifier getId() {
        return PACKET_ID;
    }

    public DimensionsStatus status() {
        return status;
    }
}
