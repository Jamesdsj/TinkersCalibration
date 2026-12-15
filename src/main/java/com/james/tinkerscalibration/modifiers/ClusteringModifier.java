package com.james.tinkerscalibration.modifiers;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class ClusteringModifier extends NoLevelsModifier implements MeleeDamageModifierHook, BreakSpeedModifierHook, TooltipModifierHook, ConditionalStatModifierHook {
    /** Durability ratio at which the bonus switches between damage and speed */
    private static final float THRESHOLD = 0.45f;
    /** Bonus granted per point of durability ratio away from the threshold */
    private static final float BONUS_FACTOR = 0.4f;

    /** Durability ratio cache per player, valid for a single tick to avoid rescanning the whole inventory for every hook */
    private final Map<Player, CachedRatio> ratioCache = Collections.synchronizedMap(new WeakHashMap<>());

    private record CachedRatio(long gameTime, float ratio) {}

    /** Gets the fraction of remaining durability of all modifiable items in the inventory, NaN when there are none */
    private float getPercentage(Player player) {
        long gameTime = player.level().getGameTime();
        CachedRatio cached = ratioCache.get(player);
        if (cached != null && cached.gameTime() == gameTime) {
            return cached.ratio();
        }
        float ratio = computePercentage(player.getInventory());
        ratioCache.put(player, new CachedRatio(gameTime, ratio));
        return ratio;
    }

    private static float computePercentage(Inventory inventory) {
        float current = 0;
        float total = 0;
        for (int i = 0, size = inventory.getContainerSize(); i < size; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) continue;
            ToolStack tool = ToolStack.from(stack);
            current += tool.getCurrentDurability();
            total += tool.getStats().get(ToolStats.DURABILITY);
        }
        // no modifiable items: keep NaN so every threshold comparison stays false and the modifier is inactive
        return total > 0 ? current / total : Float.NaN;
    }

    @Override
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier, PlayerEvent.BreakSpeed event, Direction sideHit, boolean isEffective, float miningSpeedModifier) {
        float percentage = getPercentage(event.getEntity());
        if (percentage <= THRESHOLD) {
            event.setNewSpeed(event.getNewSpeed() * (1 + (THRESHOLD - percentage) * BONUS_FACTOR));
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        Player player = context.getPlayerAttacker();
        if (player == null) {
            return damage;
        }
        float percentage = getPercentage(player);
        return percentage > THRESHOLD ? damage * (1 + (percentage - THRESHOLD) * BONUS_FACTOR) : damage;
    }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP, ModifierHooks.MELEE_DAMAGE, ModifierHooks.BREAK_SPEED, ModifierHooks.CONDITIONAL_STAT);
    }
    @Override
    public float modifyStat(IToolStackView tool, ModifierEntry modifier, LivingEntity living, FloatToolStat stat, float baseValue, float multiplier) {
        // skip the inventory lookup entirely for stats this modifier does not touch
        if (!(living instanceof Player player) || (stat != ToolStats.PROJECTILE_DAMAGE && stat != ToolStats.DRAW_SPEED)) {
            return baseValue;
        }
        float percentage = getPercentage(player);
        if (stat == ToolStats.PROJECTILE_DAMAGE) {
            return percentage > THRESHOLD ? baseValue * (1 + (percentage - THRESHOLD) * BONUS_FACTOR) : baseValue;
        }
        return percentage <= THRESHOLD ? baseValue * (1 + (THRESHOLD - percentage) * BONUS_FACTOR) : baseValue;
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (player == null || tooltipKey != TooltipKey.SHIFT) {
            return;
        }
        boolean harvest = tool.hasTag(TinkerTags.Items.HARVEST);
        if (!harvest && !tool.hasTag(TinkerTags.Items.RANGED)) {
            return;
        }
        float percentage = getPercentage(player);
        if (Float.isNaN(percentage)) {
            return;
        }
        if (harvest) {
            if (percentage > THRESHOLD) {
                TooltipModifierHook.addPercentBoost(modifier.getModifier(), Component.translatable("modifier.tinkerscalibration.clustering.attack_damage"), (percentage - THRESHOLD) * BONUS_FACTOR, tooltip);
            } else {
                TooltipModifierHook.addPercentBoost(modifier.getModifier(), Component.translatable("modifier.tinkerscalibration.clustering.mining_speed"), (THRESHOLD - percentage) * BONUS_FACTOR, tooltip);
            }
        } else {
            if (percentage > THRESHOLD) {
                TooltipModifierHook.addPercentBoost(modifier.getModifier(), Component.translatable("modifier.tinkerscalibration.clustering.projectile_damage"), (percentage - THRESHOLD) * BONUS_FACTOR, tooltip);
            } else {
                TooltipModifierHook.addPercentBoost(modifier.getModifier(), Component.translatable("modifier.tinkerscalibration.clustering.draw_speed"), (THRESHOLD - percentage) * BONUS_FACTOR, tooltip);
            }
        }
    }
}
