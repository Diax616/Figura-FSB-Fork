package org.figuramc.figura.server.packets.s2c;

import org.figuramc.figura.server.dimensions.FiguraDimensions;
import org.figuramc.figura.server.packets.Packet;
import org.figuramc.figura.server.utils.IFriendlyByteBuf;
import org.figuramc.figura.server.utils.Identifier;

import java.util.UUID;

/**
 * The dimensions now in effect for a player, as decided by the server. Sent to every connected user,
 * including the target itself, which takes it as the confirmation of its request.
 */
public class S2CDimensionsPacket implements Packet {
    public static final Identifier PACKET_ID = new Identifier("figura", "s2c/dimensions");

    private final UUID target;
    private final FiguraDimensions dimensions;

    public S2CDimensionsPacket(UUID target, FiguraDimensions dimensions) {
        this.target = target;
        this.dimensions = dimensions;
    }

    public S2CDimensionsPacket(IFriendlyByteBuf buf) {
        target = buf.readUUID();
        dimensions = FiguraDimensions.read(buf);
    }

    @Override
    public void write(IFriendlyByteBuf buf) {
        buf.writeUUID(target);
        dimensions.write(buf);
    }

    @Override
    public Identifier getId() {
        return PACKET_ID;
    }

    public UUID target() {
        return target;
    }

    public FiguraDimensions dimensions() {
        return dimensions;
    }
}
