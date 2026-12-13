package org.figuramc.figura.mixin;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.figuramc.figura.dimensions.PlayerDimensions;
import org.figuramc.figura.server.dimensions.FiguraDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies the FSB dimensions multipliers (see {@link PlayerDimensions}) to the vanilla dimensions and
 * eye height of every pose. Runs on both sides, so the server and the clients compute the same hitbox.
 */
@Mixin(Player.class)
public abstract class PlayerDimensionsMixin {

    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void figura$scaleDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        FiguraDimensions dimensions = PlayerDimensions.get((Player) (Object) this);
        if (dimensions != null) {
            // fixed dimensions (sleeping) are left as they are by scale()
            cir.setReturnValue(cir.getReturnValue().scale(dimensions.width(), dimensions.height()));
        }
    }

    @Inject(method = "getStandingEyeHeight", at = @At("RETURN"), cancellable = true)
    private void figura$scaleEyeHeight(Pose pose, EntityDimensions size, CallbackInfoReturnable<Float> cir) {
        if (size.fixed) return; // the hitbox wasn't scaled either
        FiguraDimensions dimensions = PlayerDimensions.get((Player) (Object) this);
        if (dimensions != null) {
            cir.setReturnValue(cir.getReturnValueF() * dimensions.eye());
        }
    }
}
