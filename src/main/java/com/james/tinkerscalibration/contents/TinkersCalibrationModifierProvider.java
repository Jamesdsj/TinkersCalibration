package com.james.tinkerscalibration.contents;

import com.james.tinkerscalibration.Utils;
import com.james.tinkerscalibration.modules.HydrophilousProjectileModule;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import slimeknights.tconstruct.library.data.tinkering.AbstractModifierProvider;
import slimeknights.tconstruct.library.json.LevelingInt;
import slimeknights.tconstruct.library.modifiers.modules.build.StatBoostModule;
import slimeknights.tconstruct.library.modifiers.util.ModifierLevelDisplay;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

public class TinkersCalibrationModifierProvider extends AbstractModifierProvider implements IConditionBuilder {
    public TinkersCalibrationModifierProvider(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void addModifiers() {
        buildModifier(Utils.hydrophilous_projectile).levelDisplay(ModifierLevelDisplay.DEFAULT)
                .addModule(StatBoostModule.add(ToolStats.WATER_INERTIA).flat(0.5f))
                .addModule(new HydrophilousProjectileModule(LevelingInt.flat(100)))
                ;
    }

    @Override
    public String getName() {
        return "Tinkers' Calibration Modifiers";
    }
}
