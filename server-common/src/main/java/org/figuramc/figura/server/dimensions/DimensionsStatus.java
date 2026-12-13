package org.figuramc.figura.server.dimensions;

/**
 * Result of applying a dimensions request on the server. Sent to the client by ordinal.
 */
public enum DimensionsStatus {
    /** The new dimensions are in effect. */
    APPLIED,
    /** The player would collide with blocks or entities with the bigger hitbox. */
    NO_SPACE,
    /** The request had NaN or infinite values. */
    INVALID,
    /** This server platform can't change player dimensions (for example the Spigot plugin). */
    UNSUPPORTED;

    private static final DimensionsStatus[] VALUES = values();

    public static DimensionsStatus byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : UNSUPPORTED;
    }
}
