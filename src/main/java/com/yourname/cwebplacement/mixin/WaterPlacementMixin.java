package com.yourname.cwebplacement.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.yourname.cwebplacement.CwebPlacement;
import com.yourname.cwebplacement.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class WaterPlacementMixin {

    private static boolean cwebplacement$waterHandling = false;

    @Inject(
            method = "useItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cwebplacement$sneakWaterPlace(
            Player player,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (!ModConfig.get().waterPlacementEnabled) return;
        if (cwebplacement$waterHandling) return;
        if (hand != InteractionHand.MAIN_HAND) return;
        if (!player.isShiftKeyDown()) return;

        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() == Items.WATER_BUCKET) return; // already on it, let vanilla handle

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.gameMode == null) return;

        LocalPlayer clientPlayer = (LocalPlayer) player;

        // Find water bucket in hotbar
        int waterSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (clientPlayer.getInventory().getItem(i).getItem() == Items.WATER_BUCKET) {
                waterSlot = i;
                break;
            }
        }

        if (waterSlot == -1) return;

        // Switch to water bucket slot and stay there
        clientPlayer.getInventory().setSelectedSlot(waterSlot);
        clientPlayer.connection.send(new ServerboundSetCarriedItemPacket(waterSlot));

        cwebplacement$waterHandling = true;
        try {
            InteractionResult result = mc.gameMode.useItem(clientPlayer, InteractionHand.MAIN_HAND);
            cir.setReturnValue(result);
        } catch (Throwable t) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Water placement failed", t);
            cir.setReturnValue(InteractionResult.PASS);
        } finally {
            cwebplacement$waterHandling = false;
        }
    }
}