package org.betterx.bclib.mixin.common.shears;

import org.betterx.bclib.items.tool.BaseShearsItem;

import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MushroomCow.class)
public class MushroomCowMixin {
    //MC 26.2: mobInteract no longer calls ItemStack.canPerformAction, the shears check is a
    //plain itemStack.is(Items.SHEARS). is(T) comes from the generic TypedInstance<T>, so the
    //call site erases to is(Ljava/lang/Object;)Z. This also wraps the is(Items.BOWL) check,
    //which we pass through unchanged.
    @WrapOperation(
            method = "mobInteract",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Ljava/lang/Object;)Z"
            ),
            remap = false,
            require = 0
    )
    private boolean bclib_isShears(ItemStack stack, Object item, Operation<Boolean> original) {
        return original.call(stack, item) || (item == Items.SHEARS && BaseShearsItem.isShear(stack));
    }
}
