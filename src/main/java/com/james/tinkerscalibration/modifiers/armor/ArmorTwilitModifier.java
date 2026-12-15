package com.james.tinkerscalibration.modifiers.armor;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.TinkersCalibrationArmorModifiers;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import twilightforest.world.registration.TFGenerationSettings;

import java.util.UUID;
import java.util.function.BiConsumer;

public class ArmorTwilitModifier extends Modifier implements AttributesModifierHook {
    private static final ResourceLocation KEY = new ResourceLocation(TinkersCalibration.MODID, "armor_twilit");
    private static final TinkerDataCapability.TinkerDataKey<Integer> TWILIT = TConstruct.createKey("twilit_armor");

    public ArmorTwilitModifier() {
        super();
        MinecraftForge.EVENT_BUS.addListener(ArmorTwilitModifier::onUpdateApply);
    }

    public boolean isArmor(EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        if (isArmor(slot)) {
            String uuid = "";
            String uuid2 = "";
            switch (slot) {
                case HEAD -> {
                    uuid = "8abecfa7-84ec-43b7-8820-8289090b80db";
                    uuid2 = "b845482e-3ddf-416e-aeba-861644081d42";
                }
                case CHEST -> {
                    uuid = "c0fca4fc-0e88-415d-a410-c321c6c81ab3";
                    uuid2 = "0c9c9ba9-4057-4caf-b7c3-8b1fe51ea3ae";
                }
                case LEGS -> {
                    uuid = "84ce611b-eb83-4214-9f81-537a774d0c05";
                    uuid2 = "52f5011f-9657-4bdd-858b-68ea0e07f2fd";
                }
                case FEET -> {
                    uuid = "a32562b3-3eb5-49fe-9e8d-b7506693a966";
                    uuid2 = "a1d63009-4295-4499-b126-08efb3d0803c";
                }
            }
            if (tool.getPersistentData().getFloat(KEY) == 1) {
                consumer.accept(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(UUID.fromString(uuid), Attributes.ARMOR_TOUGHNESS.getDescriptionId(), 2, AttributeModifier.Operation.ADDITION));
            } else {
                consumer.accept(Attributes.ARMOR, new AttributeModifier(UUID.fromString(uuid2), Attributes.ARMOR.getDescriptionId(), 2, AttributeModifier.Operation.ADDITION));
            }
        }
    }

    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES);
        hookBuilder.addModule(new ArmorLevelModule(TWILIT, false, null));
    }

    private static void onUpdateApply(LivingEvent.LivingTickEvent evt) {
        LivingEntity living = evt.getEntity();
        if (!living.isSpectator() && !living.getCommandSenderWorld().isClientSide && living.isAlive()) {
            EquipmentContext context = new EquipmentContext(living);
            if (context.hasModifiableArmor()) {
                living.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
                    int level = holder.get(TWILIT, 0);
                    if (level > 0) {
                        addPersistentData(context, living);
                    }
                });
            }
        }
    }

    public static void addPersistentData(EquipmentContext context, LivingEntity living) {
        ModDataNBT persistentData;
        Level world = living.getCommandSenderWorld();
        if (context.getToolInSlot(EquipmentSlot.LEGS) instanceof ToolStack tool) {
            persistentData = tool.getPersistentData();
            int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
            if (level > 0) {
                if (world.dimension().equals(TFGenerationSettings.DIMENSION_KEY)) {
                    if (persistentData.getFloat(KEY) == 0)
                        persistentData.putFloat(KEY, 1);
                } else {
                    persistentData.remove(KEY);
                }
            }
        }
        if (context.getToolInSlot(EquipmentSlot.HEAD) instanceof ToolStack tool) {
            persistentData = tool.getPersistentData();
            int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
            if (level > 0) {
                if (world.dimension().equals(TFGenerationSettings.DIMENSION_KEY)) {
                    if (persistentData.getFloat(KEY) == 0)
                        persistentData.putFloat(KEY, 1);
                } else {
                    persistentData.remove(KEY);
                }
            }
        }
        if (context.getToolInSlot(EquipmentSlot.CHEST) instanceof ToolStack tool) {
            persistentData = tool.getPersistentData();
            int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
            if (level > 0) {
                if (world.dimension().equals(TFGenerationSettings.DIMENSION_KEY)) {
                    if (persistentData.getFloat(KEY) == 0)
                        persistentData.putFloat(KEY, 1);
                } else {
                    persistentData.remove(KEY);
                }
            }
        }
        if (context.getToolInSlot(EquipmentSlot.FEET) instanceof ToolStack tool) {
            persistentData = tool.getPersistentData();
            int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
            if (level > 0) {
                if (world.dimension().equals(TFGenerationSettings.DIMENSION_KEY)) {
                    if (persistentData.getFloat(KEY) == 0)
                        persistentData.putFloat(KEY, 1);
                } else {
                    persistentData.remove(KEY);
                }
            }
        }
    }
}
