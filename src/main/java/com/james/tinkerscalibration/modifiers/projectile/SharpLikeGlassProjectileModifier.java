package com.james.tinkerscalibration.modifiers.projectile;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import slimeknights.mantle.util.CombatHelper;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.ArmorLootingModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.LootingModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.LootingContext;
import slimeknights.tconstruct.library.tools.nbt.DummyToolStack;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.shared.TinkerEffects;

import javax.annotation.Nullable;

public class SharpLikeGlassProjectileModifier extends Modifier implements ProjectileHitModifierHook {
    private static void applyEffect(IToolStackView tool, @Nullable LivingEntity holder, LivingEntity target, int level, @Nullable EquipmentSlot slot) {
        // determine looting
        int looting = 0;
        DamageSource source = CombatHelper.damageSource(TinkerDamageTypes.BLEEDING, target);
        if (holder != null) {
            LootingContext context = new LootingContext(holder, target, source, slot);
            // fetch slot looting for the melee hook
            looting = LootingModifierHook.getLooting(tool, context, looting);
            // fetch armor looting
            looting = ArmorLootingModifierHook.getLooting(null, context, looting);
        }

        // 81 ticks will do about 4 damage
        applyEffect(target, level, looting);
    }

    /** Applies the effect to the target */
    private static void applyEffect(LivingEntity target, int level, int looting) {
        int duration = level * 2 * 30;
        MobEffectInstance existing = target.getEffect(TinkerEffects.bleeding.get());
        if (existing != null && existing.getAmplifier() == looting) {
            duration += existing.getDuration();
        } else {
            // add a small delay so first damage happens in about a second
            // skip when already present so we continue on the same clock and don't repeat a damage
            duration += 29;
        }
        TinkerEffects.bleeding.get().apply(target, duration, looting, true);
    }@Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }
    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target, boolean notBlocked) {
        if (target != null && (!(projectile instanceof AbstractArrow arrow) || arrow.isCritArrow()) && target.isAlive()) {
            Entity owner = projectile.getOwner();
            if (owner != null) {
                target.setLastHurtMob(owner);
            }
            // can only use looting hook if we have an attacker living
            if (attacker != null) {
                applyEffect(new DummyToolStack(Items.AIR, modifiers, persistentData), attacker, target, modifier.getLevel(), null);
            } else {
                applyEffect(target, modifier.getLevel(), 0);
            }
        }projectile.getCommandSenderWorld().playSound(null, projectile.getOnPos(), SoundEvents.GLASS_BREAK, SoundSource.BLOCKS);
        projectile.discard();
        return false;
    }

    @Override
    public boolean onProjectileHitsBlock(ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier, Projectile projectile, BlockHitResult hit, @org.jetbrains.annotations.Nullable LivingEntity owner) {
        projectile.getCommandSenderWorld().playSound(null, projectile.getOnPos(), SoundEvents.GLASS_BREAK, SoundSource.BLOCKS);
        projectile.discard();
        return ProjectileHitModifierHook.super.onProjectileHitsBlock(modifiers, persistentData, modifier, projectile, hit, owner);
    }
}
