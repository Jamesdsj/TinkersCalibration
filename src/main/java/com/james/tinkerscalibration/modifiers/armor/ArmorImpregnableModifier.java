package com.james.tinkerscalibration.modifiers.armor;


import com.james.tinkerscalibration.Utils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;

public class ArmorImpregnableModifier extends Modifier implements ToolDamageModifierHook {
    private static final TinkerDataCapability.TinkerDataKey<Integer> IMPREGNABLE = TConstruct.createKey("impregnable");

    public ArmorImpregnableModifier() {
        super();
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ArmorImpregnableModifier::onHurt);
    }

    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_DAMAGE);
        hookBuilder.addModule(new ArmorLevelModule(IMPREGNABLE, false, null));
    }
    private static void onHurt(LivingHurtEvent event) {
        LivingEntity living = event.getEntity();
        Entity attacker = event.getSource().getEntity();
        living.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
            int level = holder.get(IMPREGNABLE, 0);
            if (level > 0 && attacker != null) {
                if (event.getAmount() != 0) {
                    int effectLevel = Math.min(7, TinkerEffect.getAmplifier(living, Utils.impregnableEffect.get()) + 1);
                    Utils.impregnableEffect.get().apply(living, 5 * 20, effectLevel, true);
                }
            }
        });
    }

    private static float getBonus(LivingEntity living, RegistryObject<? extends TinkerEffect> effect, ModifierEntry modifier, float scale) {
        int effectLevel = TinkerEffect.getLevel(living, effect.get()) + 1;
        return modifier.getLevel() * effectLevel / scale;
    }
    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount, @Nullable LivingEntity holder) {
        if(holder != null) {
            float bonus = getBonus(holder, Utils.impregnableEffect, modifier, 6);
            int off = 0;
            for (int i = 0; i < amount; i++) {
                if (RANDOM.nextFloat() >= 1 / bonus) {
                    off++;
                }
            }
            return amount - off;
        }
        return amount;
    }
}
