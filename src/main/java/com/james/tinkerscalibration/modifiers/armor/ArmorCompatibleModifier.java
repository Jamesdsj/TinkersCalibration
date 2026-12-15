package com.james.tinkerscalibration.modifiers.armor;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.common.ForgeMod;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.shared.TinkerAttributes;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

public class ArmorCompatibleModifier extends Modifier implements ToolStatsModifierHook, AttributesModifierHook {
    private static final Component MINING_SPEED = TConstruct.makeTranslation("modifier", "compatible.mining_speed");
    public boolean isArmor(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }
    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        if (isArmor(slot)) {
            String uuid = "";
            String uuid2 = "";
            switch(slot){
                case HEAD->{
                    uuid = "eba0ea2b-8738-472e-8af1-b4b68a1e82e7";
                    uuid2 = "d1625036-328a-4c53-9cfe-f945d2163589";
                }
                case CHEST-> {
                    uuid = "8d76aa23-28bf-437f-bf0a-67c6dadd7eab";
                    uuid2 = "6ae0eb2e-e0b5-4231-8239-eef1c2c28de4";
                }
                case LEGS-> {
                    uuid = "bcd3ec73-61a9-4070-b21a-72bf635a04db";
                    uuid2 = "8c01a1aa-ca79-49f9-8b70-5a3e5d150eae";
                }
                case FEET-> {
                    uuid = "1c8b4063-2b33-4656-9c24-39f020fe9ce1";
                    uuid2 = "4f853e85-ca29-4f5a-bfab-7840b9bb2762";
                }
            }
            consumer.accept(Attributes.ATTACK_DAMAGE, new AttributeModifier(UUID.fromString(uuid), Attributes.ATTACK_DAMAGE.getDescriptionId(), modifier.getLevel() * 0.08, AttributeModifier.Operation.MULTIPLY_BASE));
            consumer.accept(TinkerAttributes.MINING_SPEED_MULTIPLIER.get(), new AttributeModifier(UUID.fromString(uuid2), Attributes.ATTACK_DAMAGE.getDescriptionId(), modifier.getLevel() * 0.1, AttributeModifier.Operation.MULTIPLY_BASE));

        }
    }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES, ModifierHooks.TOOL_STATS);
    }
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        //ToolStats.MINING_SPEED.multiply(builder, 1 + 0.2 * modifier.getLevel());
    }

}