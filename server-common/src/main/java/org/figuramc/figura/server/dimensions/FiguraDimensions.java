package org.figuramc.figura.server.dimensions;

import org.figuramc.figura.server.utils.IFriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

/**
 * Player size multipliers requested by an avatar through FSB, applied on top of the vanilla
 * dimensions of every pose. {@code eye} multiplies the vanilla eye height.
 * <p>
 * Every limit is hardcoded on purpose: the server is the authority and there is no config for them.
 */
public record FiguraDimensions(float width, float height, float eye) {
    public static final FiguraDimensions NORMAL = new FiguraDimensions(1f, 1f, 1f);

    /** Smallest allowed multiplier for width, height and eye height. */
    public static final float MIN_SCALE = 0.5f;
    /** Largest allowed multiplier for width, height and eye height. */
    public static final float MAX_SCALE = 2.0f;
    /** Multipliers are rounded to this many steps per unit (0.01). */
    private static final float STEPS_PER_UNIT = 100f;
    /** Ticks a player has to wait between two applied (or rejected) changes. */
    public static final int COOLDOWN_TICKS = 10;

    /**
     * Applies the rules to raw values: clamps them to {@link #MIN_SCALE}..{@link #MAX_SCALE}, rounds them
     * to 0.01 and keeps the eye multiplier at or below the height multiplier, so the eyes never end up
     * higher inside the hitbox than in vanilla.
     *
     * @return the sanitized dimensions, or {@code null} if a value is NaN or infinite
     */
    public static @Nullable FiguraDimensions sanitize(float width, float height, float eye) {
        if (!Float.isFinite(width) || !Float.isFinite(height) || !Float.isFinite(eye)) return null;
        float w = quantize(clamp(width));
        float h = quantize(clamp(height));
        float e = Math.min(quantize(clamp(eye)), h);
        return new FiguraDimensions(w, h, e);
    }

    /** Same as {@link #sanitize(float, float, float)} applied to these values. */
    public @Nullable FiguraDimensions sanitized() {
        return sanitize(width, height, eye);
    }

    public boolean isNormal() {
        return equals(NORMAL);
    }

    /** True if this is wider or taller than {@code other}, so the new hitbox needs free space. */
    public boolean growsFrom(FiguraDimensions other) {
        return width > other.width || height > other.height;
    }

    public void write(IFriendlyByteBuf buf) {
        buf.writeInt(Float.floatToIntBits(width));
        buf.writeInt(Float.floatToIntBits(height));
        buf.writeInt(Float.floatToIntBits(eye));
    }

    /** Reads raw values. The server must {@link #sanitized() sanitize} what a client sends. */
    public static FiguraDimensions read(IFriendlyByteBuf buf) {
        float width = Float.intBitsToFloat(buf.readInt());
        float height = Float.intBitsToFloat(buf.readInt());
        float eye = Float.intBitsToFloat(buf.readInt());
        return new FiguraDimensions(width, height, eye);
    }

    private static float clamp(float value) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
    }

    private static float quantize(float value) {
        return Math.round(value * STEPS_PER_UNIT) / STEPS_PER_UNIT;
    }
}
