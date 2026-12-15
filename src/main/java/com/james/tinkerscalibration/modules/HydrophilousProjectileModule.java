package com.james.tinkerscalibration.modules;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.json.LevelingInt;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ScheduledProjectileTaskModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.utils.Schedule;

import javax.annotation.Nullable;
import java.util.List;

public record HydrophilousProjectileModule(LevelingInt delay) implements ModifierModule, ScheduledProjectileTaskModifierHook {
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<HydrophilousProjectileModule>defaultHooks(ModifierHooks.SCHEDULE_PROJECTILE_TASK);
    public static final RecordLoadable<HydrophilousProjectileModule> LOADER = RecordLoadable.create(LevelingInt.LOADABLE.directField(HydrophilousProjectileModule::delay), HydrophilousProjectileModule::new);

    @Override
    public RecordLoadable<HydrophilousProjectileModule> getLoader() {
        return LOADER;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return DEFAULT_HOOKS;
    }


    @Override
    public void scheduleProjectileTask(IToolStackView tool, ModifierEntry modifier, ItemStack ammo, Projectile projectile, @javax.annotation.Nullable AbstractArrow arrow, ModDataNBT persistentData, Schedule.Scheduler scheduler) {
        scheduler.add(0, delay.computeForLevel(modifier.getEffectiveLevel()));
    }

    @Override
    public void onScheduledProjectileTask(IToolStackView tool, ModifierEntry modifier, ItemStack ammo, Projectile projectile, @Nullable AbstractArrow arrow, ModDataNBT persistentData, int task) {
        if (task % 10 == 0 && !projectile.level().isClientSide && projectile.isInWater()) {
            projectile.setDeltaMovement(projectile.getDeltaMovement().scale(1 + 0.05f * modifier.getLevel()));
        }
    }
}

