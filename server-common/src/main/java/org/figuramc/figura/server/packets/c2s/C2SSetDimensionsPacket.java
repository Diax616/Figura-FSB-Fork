package org.figuramc.figura.server.packets.c2s;

import org.figuramc.figura.server.dimensions.FiguraDimensions;
import org.figuramc.figura.server.packets.Packet;
import org.figuramc.figura.server.utils.IFriendlyByteBuf;
import org.figuramc.figura.server.utils.Identifier;

/**
 * Asks the server to change the sender's dimensions. {@link FiguraDimensions#NORMAL} resets them.
 */
public class C2SSetDimensionsPacket implements Packet {
    public static final Identifier PACKET_ID = new Identifier("figura", "c2s/dimensions");

    private final FiguraDimensions dimensions;

    public C2SSetDimensionsPacket(FiguraDimensions dimensions) {
        this.dimensions = dimensions;
    }

    public C2SSetDimensionsPacket(IFriendlyByteBuf buf) {
        dimensions = FiguraDimensions.read(buf);
    }

    @Override
    public void write(IFriendlyByteBuf buf) {
        dimensions.write(buf);
    }

    @Override
    public Identifier getId() {
        return PACKET_ID;
    }

    /** Raw values as sent by the client: not sanitized yet. */
    public FiguraDimensions dimensions() {
        return dimensions;
    }
}
