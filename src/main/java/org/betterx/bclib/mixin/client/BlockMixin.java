package org.betterx.bclib.mixin.client;

import org.betterx.bclib.interfaces.SurvivesOnSpecialGround;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import com.google.common.collect.Lists;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;

@Mixin(value = Item.class)
public class BlockMixin {
    // MC 26.2 removed Block#appendHoverText; tooltips are now built via
    // Item#appendHoverText(ItemStack, TooltipContext, TooltipDisplay, Consumer, TooltipFlag).
    // require=0 makes this injection optional so it won't crash if the signature drifts between mappings
    @Inject(method = "appendHoverText", at = @At("HEAD"), require = 0)
    void bclib_appendSurvivalBlock(
            ItemStack itemStack,
            Item.TooltipContext tooltipContext,
            TooltipDisplay tooltipDisplay,
            Consumer<Component> consumer,
            TooltipFlag tooltipFlag,
            CallbackInfo ci
    ) {
        if ((Object) this instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof SurvivesOnSpecialGround surv) {
            List<Component> list = Lists.newArrayList();
            SurvivesOnSpecialGround.appendHoverText(surv, list);
            list.forEach(consumer);
        }
    }
}
