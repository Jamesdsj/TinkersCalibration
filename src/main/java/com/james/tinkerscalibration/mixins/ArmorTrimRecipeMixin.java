package com.james.tinkerscalibration.mixins;

import com.james.tinkerscalibration.Utils;
import com.james.tinkerscalibration.modifiers.compat.DiamondDamageModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modules.cosmetic.TrimModule;
import slimeknights.tconstruct.tools.recipe.ArmorTrimRecipe;

@Mixin(value = ArmorTrimRecipe.class, remap = false)
public class ArmorTrimRecipeMixin {
    @Inject(method = "getValidatedResult", at = @At("RETURN"), cancellable = true)
    public void getDiamondandLapisResult(ITinkerStationContainer inv, RegistryAccess access, CallbackInfoReturnable<RecipeResult<LazyToolStack>> cir) {
        if(ModList.get().isLoaded("upgradedtrims")) {
            if (cir.getReturnValue().isSuccess()) {
                ModifierId modifier = TinkerModifiers.trim.getId();
                if (cir.getReturnValue().getResult().getTool().getPersistentData().getString(TrimModule.materialKey(modifier)).equals("minecraft:diamond")) {
                    ToolStack tool = cir.getReturnValue().getResult().getTool();
                    tool.addModifier(Utils.diamond_damage.getId(), Math.max(tool.getModifierLevel(Utils.diamond_damage.getId()), 1));
                    DiamondDamageModifier diamondModifier = (DiamondDamageModifier) Utils.diamond_damage.get();
                    diamondModifier.setAmount(tool, new ModifierEntry(Utils.diamond_damage.getId(), 1), diamondModifier.getShieldCapacity(tool, new ModifierEntry(Utils.diamond_damage.getId(), 1)));
                }
                if (!cir.getReturnValue().getResult().getTool().getPersistentData().getString(TrimModule.materialKey(modifier)).equals("minecraft:diamond") && inv.getTinkerable().getPersistentData().getString(TrimModule.materialKey(modifier)).equals("minecraft:diamond")) {
                    ToolStack tool = cir.getReturnValue().getResult().getTool();
                    tool.removeModifier(Utils.diamond_damage.getId(), tool.getModifierLevel(Utils.diamond_damage.getId()));
                }
                if (cir.getReturnValue().getResult().getTool().getPersistentData().getString(TrimModule.materialKey(modifier)).equals("minecraft:lapis") && !inv.getTinkerable().getPersistentData().getString(TrimModule.materialKey(modifier)).equals("minecraft:lapis")) {
                    ToolStack tool = cir.getReturnValue().getResult().getTool();
                    tool.getPersistentData().addSlots(SlotType.UPGRADE, 1);
                }
                if (!cir.getReturnValue().getResult().getTool().getPersistentData().getString(TrimModule.materialKey(modifier)).equals("minecraft:lapis") && inv.getTinkerable().getPersistentData().getString(TrimModule.materialKey(modifier)).equals("minecraft:lapis")) {
                    ToolStack tool = cir.getReturnValue().getResult().getTool();
                    tool.getPersistentData().addSlots(SlotType.UPGRADE, -1);
                    Component toolValidation = tool.tryValidate();
                    if (toolValidation != null) {
                        cir.setReturnValue(RecipeResult.failure(toolValidation));
                    }
                }
            }
        }
    }
}
