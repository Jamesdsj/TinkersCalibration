package com.james.tinkerscalibration.mixins;

import com.james.tinkerscalibration.Utils;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;

import static com.james.tinkerscalibration.modifiers.armor.ArmorAfterTasteModifier.AFT;
import static com.james.tinkerscalibration.modifiers.armor.ArmorFoodTherapyModifier.FOOD;
import static com.james.tinkerscalibration.modifiers.armor.ArmorSatiationModifier.SAT;

@Mixin(Player.class)
public abstract class PlayerEatMixin {
    @Inject(method = "eat", at = @At("HEAD"))
    public void eat(Level p_36185_, ItemStack p_36186_, CallbackInfoReturnable<ItemStack> cir) {
        Player player = (Player) (Object) this;
        player.getCapability(TinkerDataCapability.CAPABILITY).ifPresent((holder) -> {
            FoodProperties properties = p_36186_.getFoodProperties(player);
            if (properties != null) {
                int level = holder.get(SAT, 0);
                if (level > 0) {
                    FoodData data = player.getFoodData();
                    data.eat((int) (properties.getNutrition() * 0.5f * Math.min(2, level)), properties.getSaturationModifier() * 0.5f * Math.min(2, level));

                }
                int levelf = holder.get(FOOD, 0);
                if (levelf > 0) {
                    player.heal((properties.getNutrition() + player.getMaxHealth()) * 0.25f * Math.min(levelf, 4));
                }
                int levela = holder.get(AFT, 0);
                if (levela > 0) {
                    FoodData data = player.getFoodData();
                    data.eat((int) (-properties.getNutrition() * 0.5f * Math.min(2, levela)), -properties.getSaturationModifier() * 0.5f * Math.min(2, levela));
                    player.addEffect(new MobEffectInstance(Utils.aftertasteEffect.get(), 20 * (int) Math.max(properties.getSaturationModifier() * properties.getNutrition() * 2f, properties.getNutrition())));
                }
                if (level * levela * levelf != 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40 * (int) Math.max(properties.getSaturationModifier() * properties.getNutrition() * 2f, properties.getNutrition())));
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, (int) (Math.max(properties.getSaturationModifier() * properties.getNutrition() * 2f, properties.getNutrition()) * 0.25f) - 1));
                }
            }
        });
    }
}
