package com.james.tinkerscalibration.modifiers.armor;


import com.james.tinkerscalibration.TinkersCalibrationArmorModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

import static com.james.tinkerscalibration.modifiers.armor.ArmorFoodTherapyModifier.FOOD;
import static com.james.tinkerscalibration.modifiers.armor.ArmorSatiationModifier.SAT;

public class ArmorAfterTasteModifier extends Modifier implements TooltipModifierHook{
    public static final TinkerDataCapability.TinkerDataKey<Integer> AFT = TConstruct.createKey("aftertaste_armor");

    public ArmorAfterTasteModifier() {
        super();
        }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP);
        hookBuilder.addModule(new ArmorLevelModule(AFT, false, null));
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (player != null && tooltipKey == TooltipKey.SHIFT) {
            player.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
                int level = holder.get(SAT, 0);
                int levelf = holder.get(FOOD, 0);
                int levela = holder.get(AFT, 0);
                if (level * levela * levelf != 0 && tool.getModifierLevel(TinkersCalibrationArmorModifiers.satiation.get()) == 0 && tool.getModifierLevel(TinkersCalibrationArmorModifiers.food_therapy.get()) == 0) {
                    tooltip.add((Component.translatable("modifier.tinkerscalibration.trigger_effects").withStyle(style -> style.withColor(TextColor.fromRgb(0xe6ad00)))));
                }
            });
        }
    }
}
