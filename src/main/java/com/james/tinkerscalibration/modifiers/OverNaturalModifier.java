package com.james.tinkerscalibration.modifiers;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.PlayLevelSoundEvent;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

import javax.annotation.Nullable;

public class OverNaturalModifier extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {
    /** Target whose extra hurt sound should be suppressed during the magic damage hurt call */
    private static final ThreadLocal<LivingEntity> SUPPRESSED_HURT_SOUND = new ThreadLocal<>();

    static {
        MinecraftForge.EVENT_BUS.addListener(OverNaturalModifier::onPlayLevelSound);
    }

    private static void onPlayLevelSound(PlayLevelSoundEvent.AtPosition event) {
        LivingEntity target = SUPPRESSED_HURT_SOUND.get();
        if (target != null && !target.isDeadOrDying()
                && event.getLevel() == target.level()
                && event.getPosition().distanceToSqr(target.position()) < 1.0E-6) {
            event.setCanceled(true);
        }
    }

    /**
     * Deals the extra magic damage while hiding the duplicate knockback and hurt sound
     * (the main hit / arrow already provides them). Does not touch invulnerableTime.
     */
    private static void hurtWithoutFeedback(LivingEntity target, DamageSource source, float damage) {
        if (damage <= 0) {
            return;
        }
        AttributeInstance knockbackResistance = ToolAttackUtil.disableKnockback(target);
        LivingEntity previousTarget = SUPPRESSED_HURT_SOUND.get();
        boolean suppressSound = !target.isDamageSourceBlocked(source);
        if (suppressSound) {
            SUPPRESSED_HURT_SOUND.set(target);
        }
        try {
            target.hurt(source, damage);
        } finally {
            if (suppressSound) {
                if (previousTarget == null) {
                    SUPPRESSED_HURT_SOUND.remove();
                } else {
                    SUPPRESSED_HURT_SOUND.set(previousTarget);
                }
            }
            ToolAttackUtil.enableKnockback(knockbackResistance);
        }
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        if (target != null && damageDealt > 0) {
            target.invulnerableTime = 0;
            LivingEntity attacker = context.getAttacker();
            hurtWithoutFeedback(target, attacker.damageSources().indirectMagic(attacker, attacker), damageDealt * 0.1f * modifier.getLevel());
        }
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (target != null && attacker != null && projectile instanceof AbstractArrow arrow) {
            float damage = (float) (arrow.getBaseDamage() * modifier.getLevel() * 0.1 * arrow.getDeltaMovement().length());
            hurtWithoutFeedback(target, attacker.damageSources().indirectMagic(arrow, attacker), damage);
            target.invulnerableTime = 0;
        }
        return false;
    }
}