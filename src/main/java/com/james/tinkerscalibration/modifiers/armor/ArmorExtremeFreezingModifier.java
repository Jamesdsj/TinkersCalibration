package com.james.tinkerscalibration.modifiers.armor;


import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;

import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;

import java.util.List;
import java.util.Random;

public class ArmorExtremeFreezingModifier extends Modifier {
    private static final TinkerDataCapability.TinkerDataKey<Integer> FREEZING = TConstruct.createKey("extreme_freezing_armor");

    public ArmorExtremeFreezingModifier() {
        super();
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ArmorExtremeFreezingModifier::onHurt);
        MinecraftForge.EVENT_BUS.addListener(ArmorExtremeFreezingModifier::onUpdateApply);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addModule(new ArmorLevelModule(FREEZING, false, null));
    }

    private static void onHurt(LivingHurtEvent event) {
        LivingEntity living = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        living.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
            int level = holder.get(FREEZING, 0);
            if (level > 0 && attacker instanceof LivingEntity attackerl) {

                attackerl.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                attackerl.setTicksFrozen(140 + 60 * level);
            }
        });
    }

    private static void onUpdateApply(LivingEvent.LivingTickEvent evt) {
        LivingEntity living = evt.getEntity();
        if (!living.isSpectator() && !living.getCommandSenderWorld().isClientSide && living.isAlive() && living.tickCount % 80 == 0) {
            EquipmentContext context = new EquipmentContext(living);
            if (context.hasModifiableArmor()) {
                living.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
                    int level = holder.get(FREEZING, 0);
                    if (level > 0) {
                        float range = 5 + 3 * level;
                        List<Mob> ens = living.getCommandSenderWorld().getEntitiesOfClass(Mob.class, new AABB(living.getX() - range, living.getY() - range, living.getZ() - range, living.getX() + range, living.getY() + range, living.getZ() + range));
                        if (!ens.isEmpty())
                            for (Mob en : ens) {
                                if (en == null) continue;
                                en.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                                en.setTicksFrozen(140 + 60 * level);
                            }

                        living.getCommandSenderWorld().addParticle(ParticleTypes.SNOWFLAKE,
                                living.getX() + RANDOM.nextDouble() - 0.5,
                                living.getY() + RANDOM.nextDouble(),
                                living.getZ() + RANDOM.nextDouble() - 0.5,
                                0.0D, 0.25D, 0.0D);
                    }
                });
            }
        }
    }
}
