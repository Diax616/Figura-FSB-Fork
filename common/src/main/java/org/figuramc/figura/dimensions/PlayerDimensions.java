package org.figuramc.figura.dimensions;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.figuramc.figura.server.dimensions.DimensionsStatus;
import org.figuramc.figura.server.dimensions.FiguraDimensions;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Dimensions in effect for each player, read by {@code PlayerDimensionsMixin}.
 * <p>
 * The client side and the server side keep separate maps, because both can live in the same JVM
 * (singleplayer). Only values confirmed by the FSB server are stored: the server map is filled by
 * {@code FiguraModServer}, the client map by the {@code s2c/dimensions} packet.
 * <p>
 * This class must not reference client-only classes: the mixin runs on the dedicated server too.
 */
public final class PlayerDimensions {
    private static final Map<UUID, FiguraDimensions> CLIENT = new ConcurrentHashMap<>();
    private static final Map<UUID, FiguraDimensions> SERVER = new ConcurrentHashMap<>();

    private PlayerDimensions() {
    }

    private static Map<UUID, FiguraDimensions> map(boolean clientSide) {
        return clientSide ? CLIENT : SERVER;
    }

    /** @return the dimensions for this player on its side, or {@code null} if they are the vanilla ones */
    public static @Nullable FiguraDimensions get(Player player) {
        Level level = player.level();
        if (level == null) return null;
        Map<UUID, FiguraDimensions> map = map(level.isClientSide());
        return map.isEmpty() ? null : map.get(player.getUUID());
    }

    /** @return the stored dimensions, {@link FiguraDimensions#NORMAL} if there are none */
    public static FiguraDimensions getStored(boolean clientSide, UUID player) {
        return map(clientSide).getOrDefault(player, FiguraDimensions.NORMAL);
    }

    /** Stores the dimensions; {@code NORMAL} removes the entry. Doesn't refresh the entity. */
    public static void set(boolean clientSide, UUID player, FiguraDimensions dimensions) {
        if (dimensions.isNormal()) map(clientSide).remove(player);
        else map(clientSide).put(player, dimensions);
    }

    public static void clear(boolean clientSide) {
        map(clientSide).clear();
    }

    /**
     * Refreshes the player's hitbox if it doesn't match the stored dimensions. A respawned player, a player
     * that changed dimension or one that just came into view starts with the vanilla size.
     */
    public static void ensureApplied(Player player) {
        EntityDimensions expected = player.getDimensions(player.getPose());
        if (player.getBbWidth() != expected.width || player.getBbHeight() != expected.height) {
            player.refreshDimensions();
        }
    }

    /** {@link #ensureApplied(Player)} for every stored player that {@code lookup} finds. */
    public static void ensureAllApplied(boolean clientSide, Function<UUID, Player> lookup) {
        for (UUID id : map(clientSide).keySet()) {
            Player player = lookup.apply(id);
            if (player != null) ensureApplied(player);
        }
    }

    /**
     * Applies dimensions on the server. If they make the hitbox wider or taller, the new hitbox must fit
     * where the player stands, unless {@code force} is set or the player has no collision (spectator).
     *
     * @param player the player, {@code null} if it isn't in the world: the value is only stored
     */
    public static DimensionsStatus applyOnServer(@Nullable ServerPlayer player, UUID id, FiguraDimensions dimensions, boolean force) {
        FiguraDimensions previous = getStored(false, id);
        set(false, id, dimensions);
        if (player == null) return DimensionsStatus.APPLIED;

        if (!force && !player.noPhysics && dimensions.growsFrom(previous)) {
            EntityDimensions next = player.getDimensions(player.getPose());
            AABB box = next.makeBoundingBox(player.position()).deflate(1.0E-7);
            if (!player.level().noCollision(player, box)) {
                set(false, id, previous);
                return DimensionsStatus.NO_SPACE;
            }
        }
        player.refreshDimensions();
        return DimensionsStatus.APPLIED;
    }
}
