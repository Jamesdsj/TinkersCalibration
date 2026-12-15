package com.james.tinkerscalibration.modules;

import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.primitive.BooleanLoadable;
import slimeknights.mantle.data.loadable.primitive.DoubleLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.mantle.data.predicate.entity.LivingEntityPredicate;
import slimeknights.tconstruct.library.json.math.ModifierFormula;
import slimeknights.tconstruct.library.json.variable.VariableFormula;
import slimeknights.tconstruct.library.json.variable.stat.ConditionalStatFormula;
import slimeknights.tconstruct.library.json.variable.stat.ConditionalStatVariable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.modifiers.modules.mining.ConditionalMiningSpeedModule;
import slimeknights.tconstruct.library.modifiers.modules.util.ConditionalStatTooltip;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition;
import slimeknights.tconstruct.library.modifiers.modules.util.ModifierCondition.ConditionalModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.INumericToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Set;

public record DimensionalStatModule(
        INumericToolStat<?> stat,
        Set<ResourceLocation> dimensions,
        IJsonPredicate<LivingEntity> holder,
        double value,
        boolean reverse,
        boolean percent,
        ModifierCondition<IToolStackView> condition
) implements ModifierModule, ConditionalStatModifierHook, ConditionalStatTooltip, ConditionalModule<IToolStackView> {

    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<DimensionalStatModule>defaultHooks(ModifierHooks.CONDITIONAL_STAT, ModifierHooks.TOOLTIP);

    public static final RecordLoadable<DimensionalStatModule> LOADER = RecordLoadable.create(
            ToolStats.NUMERIC_LOADER.requiredField("stat", DimensionalStatModule::stat),
            Loadables.RESOURCE_LOCATION.set().defaultField("dimensions", Set.of(), DimensionalStatModule::dimensions),
            LivingEntityPredicate.LOADER.defaultField("entity", DimensionalStatModule::holder),
            DoubleLoadable.ANY.requiredField("value", DimensionalStatModule::value),
            BooleanLoadable.INSTANCE.defaultField("reverse", false, DimensionalStatModule::reverse),
            BooleanLoadable.INSTANCE.defaultField("percent", false, DimensionalStatModule::percent),
            ModifierCondition.TOOL_FIELD,
            DimensionalStatModule::new);

    @Internal
    public DimensionalStatModule {}

    @Override
    public boolean percent() {
        return percent;
    }

    @Nullable
    @Override
    public Integer getPriority() {
        return percent() ? 75 : null;
    }

    @Override
    public float modifyStat(IToolStackView tool, ModifierEntry modifier, LivingEntity living, FloatToolStat stat, float baseValue, float multiplier) {
        if (this.stat == stat && condition.matches(tool, modifier) && matchesDimension(living)) {
            if(!percent)
                return (float) (baseValue + value * multiplier * modifier.getLevel());
            else
                return (float) (baseValue * (1 + value * multiplier * modifier.getLevel()));
        }
        return baseValue;
    }

    @Override
    public float computeTooltipValue(IToolStackView tool, ModifierEntry entry, @Nullable Player player) {
        if (player != null) {
            return matchesDimension(player) ? (float) (value * tool.getMultiplier(stat) * entry.getLevel()) + 1 : 1;
        }
        return 1;
    }

    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return DEFAULT_HOOKS;
    }

    @Override
    public RecordLoadable<DimensionalStatModule> getLoader() {
        return LOADER;
    }

    private boolean matchesDimension(LivingEntity living) {
        if(!reverse) {
            if (dimensions.isEmpty()) return true;
            return dimensions.contains(living.level().dimension().location());
        }
        else {
            if (dimensions.isEmpty()) return false;
            return !dimensions.contains(living.level().dimension().location());

        }
    }

    /* Builder */

    public static Builder stat(INumericToolStat<?> stat) {
        return new Builder(stat);
    }

    public static class Builder extends VariableFormula.Builder<Builder, DimensionalStatModule, ConditionalStatVariable> {
        private final INumericToolStat<?> stat;
        private boolean reverse = false;
        private float value;
        @Setter
        @Accessors(fluent = true)
        private Set<ResourceLocation> dimensions = Set.of();
        @Setter
        private IJsonPredicate<LivingEntity> holder = LivingEntityPredicate.ANY;

        private Builder(INumericToolStat<?> stat) {
            super(ConditionalStatFormula.VARIABLES);
            this.stat = stat;
        }
        public Builder reverse() {
            this.reverse = true;
            return this;
        }
        @Override
        protected DimensionalStatModule build(ModifierFormula formula) {
            return new DimensionalStatModule(stat, dimensions, holder, value, reverse, percent, condition);
        }
    }
}
