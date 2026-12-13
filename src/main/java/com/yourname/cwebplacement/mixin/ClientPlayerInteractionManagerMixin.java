package com.yourname.cwebplacement.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.yourname.cwebplacement.CwebPlacement;
import com.yourname.cwebplacement.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(MultiPlayerGameMode.class)
public class ClientPlayerInteractionManagerMixin {

    private static boolean cwebplacement$handling = false;

    private static final Set<Block> ALLOWED_BLOCKS = Set.of(
            Blocks.COBWEB,
            Blocks.OAK_BUTTON,
            Blocks.SPRUCE_BUTTON,
            Blocks.BIRCH_BUTTON,
            Blocks.JUNGLE_BUTTON,
            Blocks.ACACIA_BUTTON,
            Blocks.DARK_OAK_BUTTON,
            Blocks.MANGROVE_BUTTON,
            Blocks.CHERRY_BUTTON,
            Blocks.BAMBOO_BUTTON,
            Blocks.CRIMSON_BUTTON,
            Blocks.WARPED_BUTTON,
            Blocks.STONE_BUTTON,
            Blocks.POLISHED_BLACKSTONE_BUTTON,
            Blocks.PALE_OAK_BUTTON,
            Blocks.LEVER
    );

    @Inject(
            method = "interact",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cwebplacement$raycastThroughEntity(
            Player player,
            Entity entity,
            EntityHitResult entityHitResult,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        // Respect the config toggle
        if (!ModConfig.get().cobwebPlacementEnabled) return;
        if (cwebplacement$handling) return;

        ItemStack held = player.getItemInHand(hand);
        Item item = held.getItem();

        if (!(item instanceof BlockItem blockItem)) return;
        if (!ALLOWED_BLOCKS.contains(blockItem.getBlock())) return;

        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null || mc.gameMode == null || mc.player == null) return;
        if (!(player instanceof LocalPlayer)) return;

        LocalPlayer clientPlayer = mc.player;
        Level world = mc.level;

        Vec3 eyePos  = player.getEyePosition();
        Vec3 lookDir = player.getViewVector(1.0f).normalize();
        double reach  = 4.5D;
        Vec3 endPos  = eyePos.add(lookDir.scale(reach));

        Vec3 exitPoint = getAABBExitPoint(
                entity.getBoundingBox().inflate(0.05),
                eyePos,
                lookDir,
                reach
        );

        Vec3 rayStart = exitPoint != null
                ? exitPoint.add(lookDir.scale(0.02))
                : entityHitResult.getLocation().add(lookDir.scale(0.02));

        BlockHitResult blockHit = world.clip(
                new ClipContext(
                        rayStart,
                        endPos,
                        ClipContext.Block.OUTLINE,
                        ClipContext.Fluid.NONE,
                        clientPlayer
                )
        );

        if (blockHit.getType() == HitResult.Type.MISS) return;

        BlockPos  hitPos   = blockHit.getBlockPos();
        BlockState hitState = world.getBlockState(hitPos);

        if (hitState.isAir()) return;
        if (hitState.getCollisionShape(world, hitPos).isEmpty()) return;

        cwebplacement$handling = true;
        try {
            InteractionResult result = mc.gameMode.useItemOn(clientPlayer, hand, blockHit);

            CwebPlacement.LOGGER.info(
                    "[CwebPlacement] useItemOn result={} block={} entity={} pos={}",
                    result, blockItem.getBlock(), entity.getType(), hitPos
            );

            cir.setReturnValue(result);
        } catch (Throwable t) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Placement failed", t);
            cir.setReturnValue(InteractionResult.PASS);
        } finally {
            cwebplacement$handling = false;
        }
    }

    private static Vec3 getAABBExitPoint(AABB box, Vec3 origin, Vec3 dir, double maxT) {
        double[] mins = { box.minX, box.minY, box.minZ };
        double[] maxs = { box.maxX, box.maxY, box.maxZ };
        double[] os   = { origin.x, origin.y, origin.z };
        double[] ds   = { dir.x,    dir.y,    dir.z    };

        double tMax = -1;

        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(ds[axis]) < 1e-8) continue;

            double face = ds[axis] > 0 ? maxs[axis] : mins[axis];
            double t    = (face - os[axis]) / ds[axis];

            if (t < 0 || t > maxT) continue;

            Vec3    pt = origin.add(dir.scale(t));
            double[] p  = { pt.x, pt.y, pt.z };

            boolean inside = true;
            for (int other = 0; other < 3; other++) {
                if (other == axis) continue;
                if (p[other] < mins[other] - 1e-4 || p[other] > maxs[other] + 1e-4) {
                    inside = false;
                    break;
                }
            }

            if (inside && t > tMax) tMax = t;
        }

        return tMax >= 0 ? origin.add(dir.scale(tMax)) : null;
    }
}