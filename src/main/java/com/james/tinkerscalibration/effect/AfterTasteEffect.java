package com.james.tinkerscalibration.effect;

import net.minecraft.ChatFormatting;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.tools.modifiers.effect.NoMilkEffect;

public class AfterTasteEffect extends NoMilkEffect {
    public AfterTasteEffect() {
        super(MobEffectCategory.BENEFICIAL, ChatFormatting.DARK_RED.getColor(), true);

    }

    @Override
    public boolean isDurationEffectTick(int tick, int level) {
        return tick % 20 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity living, int level) {
        if(living instanceof Player player)
        {
            FoodData data = player.getFoodData();
            data.eat(1, 0.5f);

        }

    }
}