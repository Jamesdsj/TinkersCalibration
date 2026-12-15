package com.james.tinkerscalibration.modifiers.armor;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraftforge.common.ForgeMod;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.UUID;
import java.util.function.BiConsumer;

public class ArmorHydrophilousModifier extends Modifier implements AttributesModifierHook {

  public boolean isArmor(EquipmentSlot slot)
  {
    return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
  }
  @Override
  public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
    if (isArmor(slot)) {
      String uuid = "";
      switch (slot) {
        case HEAD -> {
          uuid = "bbd9d3ea-4210-4fdd-be9d-a17992589f8b";
        }
        case CHEST -> {
          uuid = "3e57e548-e9a8-493a-8bcf-de7c81b9c6a4";
        }
        case LEGS -> {
          uuid = "f243430b-ba92-4e9c-9f68-386f14aaf6df";
        }
        case FEET -> {
          uuid = "ccd9ec37-636d-4ad2-b8f2-1b17e530d6da";
        }
      }
      consumer.accept(ForgeMod.SWIM_SPEED.get(), new AttributeModifier(UUID.fromString(uuid), ForgeMod.SWIM_SPEED.toString(), 0.15f * modifier.getEffectiveLevel(), Operation.MULTIPLY_TOTAL));
    }
  }
  @Override
  protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
    hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES);
  }
}
