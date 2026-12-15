package com.james.tinkerscalibration.modifiers.projectile;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.entity.ProjectileWithPower;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

public class PatientPowerModifier extends Modifier implements ProjectileShootModifierHook {


    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier, @Nullable LivingEntity living, ItemStack stack, Projectile projectile, @Nullable AbstractArrow abstractArrow, ModDataNBT modDataNBT, boolean b) {
        if(living != null && living.getDeltaMovement().x == 0 && living.getDeltaMovement().z == 0)
        {
            if(abstractArrow != null) abstractArrow.setBaseDamage(abstractArrow.getBaseDamage() * (1 + 0.25f * modifier.getLevel()));
            else if(projectile instanceof ProjectileWithPower projectileWithPower){
                projectileWithPower.setPower(projectileWithPower.getPower() * (1 + 0.25f * modifier.getLevel()));
            }
        }
    }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_SHOT);
    }
}
