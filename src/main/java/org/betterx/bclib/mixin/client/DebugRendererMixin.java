package org.betterx.bclib.mixin.client;

import org.betterx.bclib.BCLib;
import org.betterx.bclib.interfaces.AirSelectionItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;


import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DebugRenderer.class)
public class DebugRendererMixin {
    //remap = false: NeoForge runs with mojang mappings, and the 26.2 AP mapping set does not
    //contain the (new in 26.2) emitGizmos method, tripping the obfuscation-mapping lookup
    @Inject(remap = false, method = "emitGizmos", at = @At("TAIL"))
    void bcl_emitGizmos(
            Frustum frustum,
            double camX,
            double camY,
            double camZ,
            float partialTicks,
            CallbackInfo ci
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        if (BCLib.isDevEnvironment() && minecraft.hitResult instanceof BlockHitResult blockHitResult && minecraft.player != null) {
            //will render a block outline when empty blocks are targeted
            ItemStack item = minecraft.player.getMainHandItem();
            if (item != null
                    && (item.getItem() instanceof AirSelectionItem airSelect)
                    && airSelect.renderAirSelection()
                    && blockHitResult.getType() == HitResult.Type.MISS
            ) {
                final BlockPos pos = blockHitResult.getBlockPos();
                final BlockState state = Blocks.DIRT.defaultBlockState();
                final GizmoStyle style = GizmoStyle.stroke(airSelect.airSelectionColor());

                for (AABB aabb : state.getShape(minecraft.level, pos, CollisionContext.of(minecraft.player))
                                      .toAabbs()) {
                    Gizmos.cuboid(aabb.move(pos), style);
                }
            }
        }
    }
}
