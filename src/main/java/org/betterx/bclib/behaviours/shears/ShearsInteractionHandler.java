package org.betterx.bclib.behaviours.shears;

import org.betterx.bclib.BCLib;
import org.betterx.bclib.items.tool.BaseShearsItem;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/**
 * In Minecraft 26.2 entity shearing is driven entirely by
 * {@link ShearsItem#interactLivingEntity} (via {@link IShearable}); the shear branches in
 * {@code Sheep.mobInteract}/{@code SnowGolem.mobInteract} that BCLib used to hook are gone.
 * <p>
 * This handler restores shearing support for "tag-only" shears — items that
 * {@link BaseShearsItem#isShear(ItemStack)} accepts (the {@code c:shears} item tag or tools with
 * the shears-mineable tag) but that are not {@link ShearsItem} instances and therefore never get
 * the vanilla {@code interactLivingEntity} shear behavior.
 * <p>
 * The logic mirrors {@link ShearsItem#interactLivingEntity} as closely as possible:
 * {@code isShearable} and {@code onSheared} run on both sides, drops spawn and the stack is
 * damaged only on the server, and the {@link GameEvent#SHEAR} game event fires on both sides.
 */
@EventBusSubscriber(modid = BCLib.MOD_ID)
public final class ShearsInteractionHandler {
    private ShearsInteractionHandler() {
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        final ItemStack stack = event.getItemStack();
        if (stack.isEmpty()
                || stack.getItem() instanceof ShearsItem // vanilla path already handles these
                || !BaseShearsItem.isShear(stack)) {
            return;
        }

        if (!(event.getTarget() instanceof LivingEntity entity) || !(entity instanceof IShearable target)) {
            return;
        }

        final BlockPos pos = entity.blockPosition();
        final Level level = entity.level();
        if (!target.isShearable(event.getEntity(), stack, level, pos)) {
            return;
        }

        // Mirrors ShearsItem#interactLivingEntity: onSheared runs on both sides
        // (its default implementation only produces drops on the server).
        final List<ItemStack> drops = target.onSheared(event.getEntity(), stack, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            for (ItemStack drop : drops) {
                target.spawnShearedDrop(serverLevel, pos, drop);
            }
        }

        entity.gameEvent(GameEvent.SHEAR, event.getEntity());
        if (!level.isClientSide()) {
            stack.hurtAndBreak(1, event.getEntity(), event.getHand().asEquipmentSlot());
        }

        // Consume the interaction so vanilla does not process the entity/item again.
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
