package com.james.tinkerscalibration.modifiers.armor;


import com.james.tinkerscalibration.TinkersCalibrationArmorModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.stats.ToolType;

import java.util.List;

import static com.james.tinkerscalibration.modifiers.armor.ArmorAfterTasteModifier.AFT;
import static com.james.tinkerscalibration.modifiers.armor.ArmorSatiationModifier.SAT;

public class ArmorFoodTherapyModifier extends Modifier implements TooltipModifierHook {
    public static final TinkerDataCapability.TinkerDataKey<Integer> FOOD = TConstruct.createKey("food_armor");

    public ArmorFoodTherapyModifier() {
        super();
        }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP);
        hookBuilder.addModule(new ArmorLevelModule(FOOD, false, null));
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        float bonus = Math.min(4, modifier.getLevel());
        if (player != null && tooltipKey == TooltipKey.SHIFT) {
            tooltip.add((Component.translatable("modifier.tinkerscalibration.food_therapy_head").append(String.valueOf(bonus * 0.25)).append(Component.translatable("modifier.tinkerscalibration.food_therapy_tail")).withStyle(style -> style.withColor(TextColor.fromRgb(0x6D3520)))));
            player.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
                int level = holder.get(SAT, 0);
                int levelf = holder.get(FOOD, 0);
                int levela = holder.get(AFT, 0);
                if (level * levela * levelf != 0 && tool.getModifierLevel(TinkersCalibrationArmorModifiers.satiation.get()) == 0) {
                    tooltip.add((Component.translatable("modifier.tinkerscalibration.trigger_effects").withStyle(style -> style.withColor(TextColor.fromRgb(0xe6ad00)))));
                }
            });
        }
    }
}
