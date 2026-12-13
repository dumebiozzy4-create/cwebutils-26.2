package com.yourname.cwebplacement.mixin;

import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;

import com.yourname.cwebplacement.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCooldowns.class)
public class ItemCooldownMixin {

    @Inject(
            method = "addCooldown(Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cwebplacement$cancelSwitchCooldown(ItemStack stack, int duration, CallbackInfo ci) {
        if (ModConfig.get().noItemSwitchCooldownEnabled) {
            ci.cancel();
        }
    }
}