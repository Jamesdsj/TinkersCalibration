package com.james.tinkerscalibration.mixins;

import com.rolfmao.upgradedcore.helpers.TooltipHelper;
import com.rolfmao.upgradedtrims.handlers.TooltipTrimsEvent;
import com.rolfmao.upgradedtrims.utils.check.TrimsUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.tools.item.IModifiable;

@Mixin(TooltipTrimsEvent.class)
public class TooltipTrimMixin {
    @Inject(method = "trimsDiamondDuraTooltip", at = @At(value = "INVOKE", target = "Ljava/util/List;set(ILjava/lang/Object;)Ljava/lang/Object;"), remap = false, cancellable = true)
    private static void trimsDiamondDuraTooltip(ItemTooltipEvent event, ItemStack itemStack, Integer iLine, Boolean duraLine, CallbackInfo ci) {
        ci.cancel();
    }
    @Inject(method = "trimsDiamondDuraTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasShiftDown()Z", shift = At.Shift.BY, by = 1), remap = false, cancellable = true)
    private static void trimsDiamondDuraShiftTooltip(ItemTooltipEvent event, ItemStack itemStack, Integer iLine, Boolean duraLine, CallbackInfo ci) {
        ci.cancel();
    }
    @Inject(method = "onItemTooltipEvent", at = @At(value = "INVOKE", target = "Lcom/rolfmao/upgradedcore/helpers/TooltipHelper;addEffectTooltip(Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;Lnet/minecraft/network/chat/Component;Ljava/util/List;)V"), slice = @Slice(from = @At(value = "INVOKE", target = "Lcom/rolfmao/upgradedtrims/utils/check/TrimsUtil;hasLapisTrim(Lnet/minecraft/world/item/ItemStack;)Z"), to = @At(value = "INVOKE", target = "Lcom/rolfmao/upgradedtrims/utils/check/TrimsUtil;hasAmethystTrim(Lnet/minecraft/world/item/ItemStack;)Z")), remap = false, cancellable = true)
    private void onItemTooltipEvent(ItemTooltipEvent event, CallbackInfo ci) {
        if (TrimsUtil.hasLapisTrim(event.getItemStack()) && event.getItemStack().getItem() instanceof IModifiable) {
            TooltipHelper.addEffectTooltip(event, TooltipHelper.tooltipTrim("tooltip.upgradedtrims.lapis", 4288151), TooltipHelper.tooltipDetailsList(TooltipHelper.tooltipDetailTrim(Component.translatable("tooltip.tinkerscalibration.lapis_detail", "§a1"), 1, 1)));
            ci.cancel();
        }
    }
}
