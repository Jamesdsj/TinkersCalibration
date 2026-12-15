package com.james.tinkerscalibration.mixins;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.entity.ModifiableArrow;

@Mixin(AbstractArrow.class)
public abstract class ArrowDamageMixin extends Projectile {
    private final ResourceLocation CHARGE = new ResourceLocation(TinkersCalibration.MODID, "endspeed_charge");

    protected ArrowDamageMixin(EntityType<? extends Projectile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @ModifyVariable(method = "onHitEntity", at = @At("STORE"), name = "f")
    private float modifyVelocity(float value) {
        if((Object)this instanceof ModifiableArrow arrow)
        {
            if(arrow.getPickupItem().getItem() instanceof IModifiable)
            {
                ToolStack tool = ToolStack.from(arrow.getPickupItem());
                if(tool.getModifierLevel(Utils.endspeed.get()) > 0){
                    ModDataNBT nbt = PersistentDataCapability.getOrWarn(arrow);
                    //player.displayClientMessage(Component.literal(String.valueOf(nbt.getFloat(CHARGE))), true);
                    return nbt.getFloat(CHARGE) * 3f;
                }
            }
        }
        return value;
    }

}
