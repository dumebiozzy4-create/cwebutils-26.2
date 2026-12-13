package com.yourname.cwebplacement.mixin;

import net.minecraft.world.entity.player.Player;

import com.yourname.cwebplacement.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public class PlayerEntityMixin {

    @Redirect(
            method = "getDestroySpeed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"
            )
    )
    private boolean cwebplacement$suppressAirMiningPenalty(Player player) {
        if (ModConfig.get().noAirMiningPenaltyEnabled) {
            return true; // tricks the /= 5.0f branch into never firing
        }
        return player.onGround();
    }
}