package com.james.tinkerscalibration.mixins;

import com.rolfmao.upgradedcore.utils.TrimUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modules.cosmetic.TrimModule;

@Mixin(TrimUtil.class)
public class TrimMixin {
    @Inject(method = "getTrim", at = @At("RETURN"), cancellable = true, remap = false)
    private static void getTrim(ItemStack stack, ResourceKey trimMaterials, boolean vanillaArmor, CallbackInfoReturnable<Boolean> cir) {
        if(!cir.getReturnValue()) {
            if (stack.getItem() instanceof IModifiable) {
                ToolStack tool = ToolStack.from(stack);
                ModifierId modifier = TinkerModifiers.trim.getId();
                if(tool.getPersistentData().getString(TrimModule.materialKey(modifier)).equals(String.valueOf(trimMaterials.location()))) cir.setReturnValue(true);
            }
        }
    }
}
