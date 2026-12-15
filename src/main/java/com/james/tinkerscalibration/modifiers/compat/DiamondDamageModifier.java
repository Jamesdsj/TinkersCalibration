package com.james.tinkerscalibration.modifiers.compat;

import com.rolfmao.upgradedtrims.utils.check.TrimsUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.display.DurabilityDisplayModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.DurabilityShieldModifier;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

public class DiamondDamageModifier extends DurabilityShieldModifier {
    @Override
    public int getShieldCapacity(IToolStackView tool, ModifierEntry modifier) {
        return tool.getStats().getInt(ToolStats.DURABILITY) / 2;
    }

    @Override
    public @NotNull Component getDisplayName(int level) {
        // display name without the level
        return super.getDisplayName();
    }
    @Nullable
    @Override
    public Boolean showDurabilityBar(IToolStackView tool, ModifierEntry modifier) {
        return getDamage(tool, modifier) > 0;
    }

    @Override
    public int getDurabilityWidth(IToolStackView tool, ModifierEntry modifier) {
        int shield = getShield(tool);
        if (shield > 0) {
            return Math.round(13.0F - (float)(tool.getDamage() + getDamage(tool, modifier)) * 13.0F / (float)(tool.getStats().getInt(ToolStats.DURABILITY) * 1.5));
        }
        return 0;
    }
    @Override
    public int getDurabilityRGB(IToolStackView tool, ModifierEntry modifier) {
        float stackMaxDamage = (float)(tool.getStats().getInt(ToolStats.DURABILITY) * 1.5);
        float f = Math.max(0.0F, (stackMaxDamage - (float)(tool.getDamage() + getDamage(tool, modifier))) / stackMaxDamage);
        return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
    }

    public int getDamage(IToolStackView tool, ModifierEntry modifier)
    {
        return getShieldCapacity(tool, modifier) - getShield(tool);
    }
}
