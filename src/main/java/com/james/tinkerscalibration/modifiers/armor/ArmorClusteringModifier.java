package com.james.tinkerscalibration.modifiers.armor;

import com.james.tinkerscalibration.TinkersCalibration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nonnull;
import java.util.UUID;
import java.util.function.BiConsumer;

public class ArmorClusteringModifier extends Modifier implements InventoryTickModifierHook, AttributesModifierHook {
    private final ResourceLocation KEY = new ResourceLocation(TinkersCalibration.MODID, "clustering_armor");
    public boolean isArmor(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES, ModifierHooks.INVENTORY_TICK);
    }
    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        if (isArmor(slot)) {
            float percent = tool.getPersistentData().getFloat(KEY);
            String uuid1 = "";
            String uuid2 = "";
            switch (slot) {
                case HEAD -> {
                    uuid1 = "3c6d3e21-2c8d-4b91-8c02-1ad64e871ea2";
                    uuid2 = "b319b529-0d43-4831-be9b-bfa99b26008e";
                }
                case CHEST -> {
                    uuid1 = "cdd14e30-399c-4474-8ae8-b121c58f21af";
                    uuid2 = "adca1864-b729-4c7a-9b6b-4616a977b1ca";
                }
                case LEGS -> {
                    uuid1 = "15013309-a83d-4900-b5e3-60953819e421";
                    uuid2 = "814090bc-35a6-4ca1-a1f3-4dc759126a98";
                }
                case FEET -> {
                    uuid1 = "fa247303-6614-47f3-913c-c3a3e56ff85f";
                    uuid2 = "e1b668b4-ca13-4054-8f67-2982cd4a88f4";
                }
            }
            if (percent > 0.45) {
                consumer.accept(Attributes.ARMOR, new AttributeModifier(UUID.fromString(uuid1), Attributes.ARMOR.getDescriptionId(), (percent - 0.45) * 0.4f, AttributeModifier.Operation.MULTIPLY_BASE));
            }
            else
            {
                consumer.accept(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(UUID.fromString(uuid2), Attributes.ARMOR_TOUGHNESS.getDescriptionId(), (0.45 - percent) * 0.4f, AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }
    }
    @Override
    public void onInventoryTick(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull Level world, @Nonnull LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        ModDataNBT persistentData = tool.getPersistentData();
        if (!world.isClientSide && holder instanceof Player player) {
            persistentData.putFloat(KEY, getPercentage(player.getInventory()));
        }
    }
    public float getPercentage(Inventory i) {
        int sizeInv = i.getContainerSize();
        float current = 0;
        float sum = 0;
        while (sizeInv-- > 0) {
            ItemStack stackInv = i.getItem(sizeInv);
            if (stackInv.isEmpty() || !stackInv.is(TinkerTags.Items.MODIFIABLE)) continue;
            ToolStack toolInv = ToolStack.from(stackInv);
            current += toolInv.getCurrentDurability();
            sum += toolInv.getStats().get(ToolStats.DURABILITY);
        }
        return current / sum;
    }
}
