package com.james.tinkerscalibration.modifiers.armor;


import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modifiers.slotless.OverslimeModifier;

import java.util.UUID;
import java.util.function.BiConsumer;

public class ArmorOverslimeArmyModifier extends Modifier implements AttributesModifierHook {

    public ArmorOverslimeArmyModifier() {
        super();
    }
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES);
    }
    public boolean isArmor(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }
    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        if (isArmor(slot)) {
            String uuid = "";
            String uuid2 = "";
            String uuid3 = "";
            switch(slot){
                case HEAD->{
                    uuid = "9bf29a55-81e2-4ba5-957f-596fb2a4082b";
                    uuid2 = "373ed3f2-decb-4d7b-afe1-787cd143ae63";
                    uuid3 = "1e2b05a7-3629-435c-9f56-32b4eda935d6";
                }
                case CHEST-> {
                    uuid = "ec9daf19-800c-409e-9bd1-b35786a17015";
                    uuid2 = "a829e3b5-6381-439c-93f1-db24d97b7918";
                    uuid3 = "0de3f30c-db06-49db-b890-cb998e0b3d9e";
                }
                case LEGS-> {
                    uuid = "b159118b-8a63-4cbc-b91c-7fd142145ca3";
                    uuid2 = "cb5d6766-8a42-4a7e-b9bd-ecbb82782bf1";
                    uuid3 = "7c397855-087a-4b28-b9e5-d62372b23e18";
                }
                case FEET-> {
                    uuid = "2913dde0-264b-4246-bd31-0e0dfd4424ec";
                    uuid2 = "0b2fcbfa-deaf-46fb-8351-016de617a075";
                    uuid3 = "6850a33e-7ac2-41c9-a307-1506d2dbf04d";
                }
            }
            OverslimeModifier overslime = TinkerModifiers.overslime.get();
            int current = overslime.getShield(tool);
            if (current != 0) {
                consumer.accept(Attributes.ARMOR, new AttributeModifier(UUID.fromString(uuid), Attributes.ARMOR.getDescriptionId(), Math.cbrt(current * 0.8), AttributeModifier.Operation.ADDITION));
                consumer.accept(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(UUID.fromString(uuid2), Attributes.ARMOR_TOUGHNESS.getDescriptionId(), Math.cbrt(current * 0.8), AttributeModifier.Operation.ADDITION));
                consumer.accept(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(UUID.fromString(uuid3), Attributes.KNOCKBACK_RESISTANCE.getDescriptionId(), Math.cbrt(current * 0.0012), AttributeModifier.Operation.ADDITION));
            }
        }
    }


}
