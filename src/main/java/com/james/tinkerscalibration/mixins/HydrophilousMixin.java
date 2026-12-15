package com.james.tinkerscalibration.mixins;

import com.james.tinkerscalibration.Utils;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mixin(Player.class)
public abstract class HydrophilousMixin {
    @Inject(method = "getDigSpeed", at = @At("RETURN"), cancellable = true, remap = false)
    private void tinkerscalibration$applyHydrophilousFatigueOffset(CallbackInfoReturnable<Float> cir) {
        float speed = cir.getReturnValueF();
        if (speed <= 0) {
            return;
        }
        Player player = (Player) (Object) this;
        MobEffectInstance fatigue = player.getEffect(MobEffects.DIG_SLOWDOWN);
        if (fatigue == null || !player.isEyeInFluid(FluidTags.WATER)) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(TinkerTags.Items.HARVEST) || !(stack.getItem() instanceof IModifiable)) {
            return;
        }
        ToolStack tool = ToolStack.from(stack);
        if (tool.isBroken() || tool.getModifierLevel(Utils.hydrophilous.get()) <= 0) {
            return;
        }
        int level = Math.min(fatigue.getAmplifier() + 1, 4);
        cir.setReturnValue(speed * (float) Math.pow(3.0, level));
    }
}
