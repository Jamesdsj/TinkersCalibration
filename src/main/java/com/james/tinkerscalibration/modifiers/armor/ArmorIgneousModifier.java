package com.james.tinkerscalibration.modifiers.armor;

import com.james.tinkerscalibration.TinkersCalibrationArmorModifiers;
import com.james.tinkerscalibration.TinkersCalibration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.modules.behavior.ReduceToolDamageModule;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.UUID;
import java.util.function.BiConsumer;

public class ArmorIgneousModifier extends Modifier implements ToolDamageModifierHook, AttributesModifierHook {
    private static final ResourceLocation KEY = new ResourceLocation(TinkersCalibration.MODID, "igneous_mod");

    private static final TinkerDataCapability.TinkerDataKey<Integer> IGNEOUS = TConstruct.createKey("igneous_armor");

    public ArmorIgneousModifier() {
        super();
        MinecraftForge.EVENT_BUS.addListener(ArmorIgneousModifier::onUpdateApply);
    }

    private static void onUpdateApply(LivingEvent.LivingTickEvent evt) {
        LivingEntity living = evt.getEntity();
        if (!living.isSpectator() && !living.getCommandSenderWorld().isClientSide && living.isAlive()) {
            EquipmentContext context = new EquipmentContext(living);
            if (context.hasModifiableArmor()) {
                living.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
                    ModDataNBT persistentData;
                    if (context.getToolInSlot(EquipmentSlot.LEGS) instanceof ToolStack tool) {
                        persistentData = tool.getPersistentData();
                        int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
                        if (level > 0 && persistentData.getFloat(KEY) <= 5 * level && living.isOnFire() && RANDOM.nextFloat() <= level * 0.6f && living.tickCount % 100 == 0) {
                            persistentData.putFloat(KEY, persistentData.getFloat(KEY) + 0.1f);
                        }
                    }
                    if (context.getToolInSlot(EquipmentSlot.HEAD) instanceof ToolStack tool) {
                        persistentData = tool.getPersistentData();
                        int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
                        if (level > 0 && persistentData.getFloat(KEY) <= 5 * level && living.isOnFire() && RANDOM.nextFloat() <= level * 0.6f && living.tickCount % 100 == 0) {
                            persistentData.putFloat(KEY, persistentData.getFloat(KEY) + 0.1f);
                        }
                    }
                    if (context.getToolInSlot(EquipmentSlot.CHEST) instanceof ToolStack tool) {
                        persistentData = tool.getPersistentData();
                        int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
                        if (level > 0 && persistentData.getFloat(KEY) <= 5 * level && living.isOnFire() && RANDOM.nextFloat() <= level * 0.6f && living.tickCount % 100 == 0) {
                            persistentData.putFloat(KEY, persistentData.getFloat(KEY) + 0.1f);
                        }
                    }
                    if (context.getToolInSlot(EquipmentSlot.FEET) instanceof ToolStack tool) {
                        persistentData = tool.getPersistentData();
                        int level = tool.getModifierLevel(TinkersCalibrationArmorModifiers.igneous.get());
                        if (level > 0 && persistentData.getFloat(KEY) <= 5 * level && living.isOnFire() && RANDOM.nextFloat() <= level * 0.6f && living.tickCount % 100 == 0) {
                            persistentData.putFloat(KEY, persistentData.getFloat(KEY) + 0.1f);
                        }
                    }
                });
            }
        }
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES, ModifierHooks.TOOL_DAMAGE);
        hookBuilder.addModule(new ArmorLevelModule(IGNEOUS, false, null));
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount, @javax.annotation.Nullable LivingEntity holder) {
        ModDataNBT persistentData = tool.getPersistentData();
        if (persistentData.contains(KEY, 5)) {
            float value = persistentData.getFloat(KEY);
            int level = modifier.getLevel();
            if (value >= level / 5f) {
                return ReduceToolDamageModule.reduceDamage(amount, (float) (0.1 * level));
            } else {
                return ReduceToolDamageModule.reduceDamage(amount, value / 10);
            }
        }
        return amount;
    }

    public boolean isArmor(EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        if (isArmor(slot)) {
            float current = tool.getPersistentData().getFloat(KEY);
            String uuid1 = "";
            String uuid2 = "";
            String uuid3 = "";
            switch (slot) {
                case HEAD -> {
                    uuid1 = "115d9b72-da0c-4395-bfab-2f2287d6d1eb";
                    uuid2 = "93bdef84-fac5-4445-90b6-fed434adcdfe";
                    uuid3 = "fdcd922f-7891-4d6f-bf61-226e85c1b174";
                }
                case CHEST -> {
                    uuid1 = "c9616374-9ee1-425f-b2af-c21da9e9c156";
                    uuid2 = "b25f8f49-26ae-46d6-8606-fd15f7daf224";
                    uuid3 = "6f37559b-8ad7-48b6-a44e-d48f0a215561";
                }
                case LEGS -> {
                    uuid1 = "77474c63-f605-474d-99ec-d9db1367c9d7";
                    uuid2 = "bc61e94a-1caf-4782-b25f-141faf76c54a";
                    uuid3 = "34712677-b835-4e18-998a-b4d870f80e2a";
                }
                case FEET -> {
                    uuid1 = "2d46869b-f75a-4876-818c-14dc70be5a40";
                    uuid2 = "3ed01363-24e9-494e-80ae-744e5b3bc7b6";
                    uuid3 = "6fa064a5-ea0f-4793-8cbe-5a88e0defbce";
                }
            }
            if (current != 0) {
                consumer.accept(Attributes.ARMOR, new AttributeModifier(UUID.fromString(uuid1), Attributes.ARMOR.getDescriptionId(), current, AttributeModifier.Operation.ADDITION));
                consumer.accept(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(UUID.fromString(uuid2), Attributes.ARMOR_TOUGHNESS.getDescriptionId(), current, AttributeModifier.Operation.ADDITION));
                consumer.accept(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(UUID.fromString(uuid3), Attributes.KNOCKBACK_RESISTANCE.getDescriptionId(), 0.01 * current, AttributeModifier.Operation.ADDITION));
            }
        }
    }
}
