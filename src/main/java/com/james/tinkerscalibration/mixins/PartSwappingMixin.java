package com.james.tinkerscalibration.mixins;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.modifiers.ExtraTraitModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tables.recipe.TinkerStationPartSwapping;
import slimeknights.tconstruct.tools.data.material.MaterialIds;

import java.util.List;

@Mixin(TinkerStationPartSwapping.class)
public class PartSwappingMixin {
    private static final ModifierId EXTRA_TRAIT = new ModifierId(TinkersCalibration.MODID, "extra_trait");
    private static final RecipeResult<LazyToolStack> NO_SWAP = RecipeResult.failure(TConstruct.makeTranslationKey("recipe", "extra_trait.no_swap"));

    @Inject(method = "getValidatedResult", remap = false, at = @At("RETURN"), cancellable = true)
    public void getNewResult(ITinkerStationContainer inv, RegistryAccess access, CallbackInfoReturnable<RecipeResult<LazyToolStack>> cir) {
        ToolStack original = inv.getTinkerable().copy();
        if (!cir.getReturnValue().isSuccess()) return;
        ToolStack result = cir.getReturnValue().getResult().getTool().copy();
        List<MaterialVariant> materialList = original.getMaterials().getList();
        boolean hasDiamond = false;
        boolean hasEmerald = false;
        boolean hasNetherite = false;
        for (MaterialVariant material : materialList) {
            if (material.getId().equals(new MaterialId("tinkerscalibration", "diamond"))) {
                hasDiamond = true;
            }
            if (material.getId().equals(new MaterialId("tinkerscalibration", "emerald"))) {
                hasEmerald = true;
            }
            if (material.getId().getNamespace().equals("tinkerscalibration") && material.getId().getPath().contains("netherite")) {
                hasNetherite = true;
            }
        }
        List<MaterialVariant> materialListNew = result.getMaterials().getList();
        boolean hasDiamondNow = false;
        boolean hasEmeraldNow = false;
        boolean hasNetheriteNow = false;
        for (MaterialVariant material : materialListNew) {
            if (material.getId().equals(new MaterialId("tinkerscalibration", "diamond"))) {
                hasDiamondNow = true;
            }
            if (material.getId().equals(new MaterialId("tinkerscalibration", "emerald"))) {
                hasEmeraldNow = true;
            }
            if (material.getId().getNamespace().equals("tinkerscalibration") && material.getId().getPath().contains("netherite")) {
                hasNetheriteNow = true;
            }
        }
        if (hasDiamond && !hasDiamondNow) {
            result.removeModifier(new ModifierId(TConstruct.MOD_ID, "diamond"), original.getModifierLevel(new ModifierId(TConstruct.MOD_ID, "diamond")));
        }
        if (hasEmerald && !hasEmeraldNow) {
            result.removeModifier(new ModifierId(TConstruct.MOD_ID, "emerald"), original.getModifierLevel(new ModifierId(TConstruct.MOD_ID, "emerald")));
        }
        if (hasNetherite && !hasNetheriteNow) {
            result.removeModifier(new ModifierId(TConstruct.MOD_ID, "netherite"), original.getModifierLevel(new ModifierId(TConstruct.MOD_ID, "netherite")));
        }
        Tag rawExtraTraits = original.getRestrictedNBT().get(ExtraTraitModifier.TAG_EXTRA_TRAIT);
        if (ExtraTraitModifier.hasState(original, rawExtraTraits)) {
            // 以换部件前的原始工具为准解析已消耗槽位（旧存档在这里完成迁移反推）
            int[] consumed = ExtraTraitModifier.resolveConsumed(original, rawExtraTraits);
            for (int index : consumed) {
                if (index < original.getMaterials().size() && index < result.getMaterials().size()
                        && original.getMaterial(index).getId().equals(MaterialIds.nicrosil)
                        && !result.getMaterial(index).getId().equals(MaterialIds.nicrosil)) {
                    cir.setReturnValue(NO_SWAP);
                    return;
                }
            }
            if (result.getModifierLevel(EXTRA_TRAIT) > 0) {
                // extra_trait 仍在：同步已消耗记录，并按与 addRawData 相同的公式重算可用索引
                ExtraTraitModifier.setConsumed(result.getPersistentData(), consumed);
                result.getRestrictedNBT().put(ExtraTraitModifier.TAG_EXTRA_TRAIT,
                        new IntArrayTag(ExtraTraitModifier.getAvailableIndexes(result)));
            } else {
                // 最后一个 nicrosil 被换走时 TC 不会调用 removeRawData，这里手动清理残留状态
                ExtraTraitModifier.clearState(result.getPersistentData(), result.getRestrictedNBT());
            }
        }
        cir.setReturnValue(ITinkerStationRecipe.success(result, inv));
    }
}
