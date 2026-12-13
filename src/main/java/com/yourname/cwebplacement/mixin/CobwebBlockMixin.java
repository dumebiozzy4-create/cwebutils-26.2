package com.yourname.cwebplacement.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;

import com.yourname.cwebplacement.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WebBlock.class)
public class CobwebBlockMixin {

    @Inject(
            method = "entityInside",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cwebplacement$noCobwebSlow(
            BlockState state,
            Level world,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier handler,
            boolean moving,
            CallbackInfo ci
    ) {
        if (ModConfig.get().noCobwebSlowEnabled) {
            ci.cancel();
        }
    }
}