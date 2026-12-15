package com.james.tinkerscalibration.modules;

import com.james.tinkerscalibration.Utils;
import com.legacy.structure_gel.core.util.Internal;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.json.LevelingInt;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.DamageBlockModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.DurabilityDisplayModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.special.CapacityBarHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.capacity.OverslimeModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nonnull;
import java.util.List;

public record OvershieldModule(LevelingInt a) implements ModifierModule, InventoryTickModifierHook, DamageBlockModifierHook, DurabilityDisplayModifierHook{
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<OvershieldModule>defaultHooks(ModifierHooks.INVENTORY_TICK, ModifierHooks.DAMAGE_BLOCK, ModifierHooks.DURABILITY_DISPLAY);
    public static final RecordLoadable<OvershieldModule> LOADER = RecordLoadable.create(LevelingInt.LOADABLE.directField(OvershieldModule::a), OvershieldModule::new);

    @Override
    public RecordLoadable<OvershieldModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return DEFAULT_HOOKS;
    }


    @Override
    public void onInventoryTick(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull Level world, @Nonnull LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        CapacityBarHook bar = modifier.getHook(ModifierHooks.CAPACITY_BAR);
        if (!world.isClientSide && holder.tickCount % 10 == 0 && holder instanceof Player player) {
            OverslimeModule overslime = OverslimeModule.INSTANCE;
            int level = modifier.getLevel();
            int current = overslime.getAmount(tool);
            if (current > 0 && bar.getAmount(tool) < bar.getCapacity(tool, modifier) && !player.getCooldowns().isOnCooldown(tool.getItem())) {
                bar.addAmount(tool, modifier, 1);
                overslime.addAmount(tool, modifier, -1);
            }
        }
    }
    @Nullable
    @Override
    public Boolean showDurabilityBar(IToolStackView tool, ModifierEntry modifier) {
        CapacityBarHook bar = modifier.getHook(ModifierHooks.CAPACITY_BAR);
        return bar.getAmount(tool) > 0 ? true : null;
    }

    @Override
    public int getDurabilityWidth(IToolStackView tool, ModifierEntry modifier) {
        CapacityBarHook bar = modifier.getHook(ModifierHooks.CAPACITY_BAR);
        int shield = bar.getAmount(tool);
        if (shield > 0) {
            return DurabilityDisplayModifierHook.getWidthFor(shield, bar.getCapacity(tool, modifier));
        }
        return 0;
    }
    @Override
    public int getDurabilityRGB(IToolStackView tool, ModifierEntry modifier) {
        int level = modifier.getLevel();
        CapacityBarHook bar = modifier.getHook(ModifierHooks.CAPACITY_BAR);
        int amount = bar.getAmount(tool);
        int cap = bar.getCapacity(tool, modifier);
        if (amount > 0.5f * cap) {
            return 0xadff2f;
        }
        else if (amount > 0.25f * cap) {
            return 0xffdd00;
        }
        else if (amount > 0) {
            return 0xff0000;
        }
        return -1;
    }

    public boolean fireImmune(Player player)
    {
        return player.fireImmune() || player.hasEffect(MobEffects.FIRE_RESISTANCE);
    }
    @Override
    public boolean isDamageBlocked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount) {
        CapacityBarHook bar = modifier.getHook(ModifierHooks.CAPACITY_BAR);
        if(context.getEntity() instanceof Player player && !player.isCreative()) {
            int current = bar.getAmount(tool);
            int level = modifier.getLevel();
            int value = Math.round(amount);
            if (current >= value && !source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
                if (amount <= 40) {
                    if(player.invulnerableTime == 0 || source.is(DamageTypes.ON_FIRE) && fireImmune(player)) {
                        bar.addAmount(tool, modifier, -value);
                        player.invulnerableTime += 10;
                    }
                    return true;
                } else {
                    bar.addAmount(tool, modifier, -bar.getCapacity(tool, modifier));
                    player.getCooldowns().addCooldown(tool.getItem(), 100);
                    return false;
                }
            }
            bar.addAmount(tool, modifier, -bar.getCapacity(tool, modifier));
            player.getCooldowns().addCooldown(tool.getItem(), 100);
        }
        return false;
    }
}
