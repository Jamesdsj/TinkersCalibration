package com.james.tinkerscalibration.mixins;

import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mixin(ToolStack.class)
public interface ToolNBTMixin {
    @Accessor(value = "nbt", remap = false)
    CompoundTag getNBT();

    @Accessor(value = "nbt", remap = false)
    void setNBT(CompoundTag nbt);
}
