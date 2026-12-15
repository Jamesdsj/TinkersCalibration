package com.james.tinkerscalibration.modifiers.armor;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.UUID;
import java.util.function.BiConsumer;

public class ArmorExtremeSpeedModifier extends Modifier implements AttributesModifierHook, ToolDamageModifierHook {
    public boolean isArmor(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }
    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        if (isArmor(slot)) {
            String uuid = "";
            switch(slot){
                case HEAD->{
                    uuid = "d60c3fd2-3c78-4021-8e78-8376aaa23c4b";
                }
                case CHEST-> {
                    uuid = "03fdcfe7-b66a-4c2b-bdff-714fcddd40de";
                }
                case LEGS-> {
                    uuid = "1acb658e-67ad-4059-b35e-fa0445c61d91";
                }
                case FEET-> {
                    uuid = "73c9d7e3-cc4c-46c7-b9d4-b01b172a2f48";
                }
            }
            consumer.accept(Attributes.MOVEMENT_SPEED, new AttributeModifier(UUID.fromString(uuid), Attributes.MOVEMENT_SPEED.getDescriptionId(), modifier.getLevel() * 0.1, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES, ModifierHooks.TOOL_DAMAGE);
    }
    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount, LivingEntity holder) {
        return amount + modifier.getLevel();
    }

}