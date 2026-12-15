package com.james.tinkerscalibration.modifiers;

import com.james.tinkerscalibration.contents.TinkersCalibrationDamageTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.shared.TinkerEffects;

import javax.annotation.Nullable;

public class FragileLikeGlassModifier extends Modifier implements ToolDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_DAMAGE);
    }

    @Override
    public int getPriority() {
        // Run after other durability modifiers so the extra damage is not reduced by them
        return 0;
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount, @Nullable LivingEntity holder) {
        return handleDamage(tool, modifier, amount, holder, null);
    }

    @Override
    public int beforeDamageTool(IToolStackView tool, ModifierEntry modifier, int amount, @Nullable LivingEntity holder, @Nullable ItemStack stack, ModifierId cause) {
        return handleDamage(tool, modifier, amount, holder, stack);
    }

    private int handleDamage(IToolStackView tool, ModifierEntry modifier, int amount, @Nullable LivingEntity holder, @Nullable ItemStack stack) {
        if (holder instanceof Player player && ModifierUtil.consumesResources(player)) {
            Level world = player.getCommandSenderWorld();
            int level = modifier.getLevel();
            float chance = Math.min(1.0f, 0.15f * level);
            if (RANDOM.nextFloat() < chance) {
                EquipmentSlot slot = findSlot(player, tool, stack);
                // Broadcast the break event even if the extra damage did not break the tool by design
                if (slot != null) {
                    player.broadcastBreakEvent(slot);
                } else {
                    player.broadcastBreakEvent(player.getUsedItemHand());
                }
                world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
                DamageSource source = TinkerDamageTypes.source(world.registryAccess(), TinkersCalibrationDamageTypes.FIBERGLASS_PRICK);
                if (player.hurt(source, 2 * level)) {
                    player.addEffect(new MobEffectInstance(TinkerEffects.bleeding.get(), 40));
                }
                return amount + 5 * level;
            }
        }
        return amount;
    }

    @Nullable
    private static EquipmentSlot findSlot(LivingEntity entity, IToolStackView tool, @Nullable ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (entity.getItemBySlot(slot) == stack) {
                    return slot;
                }
            }
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack slotStack = entity.getItemBySlot(slot);
            if (!slotStack.isEmpty() && tool.isSameStack(slotStack)) {
                return slot;
            }
        }
        return null;
    }
}