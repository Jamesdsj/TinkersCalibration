package com.james.tinkerscalibration.modules;

import com.james.tinkerscalibration.Utils;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.json.LevelingInt;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.modifiers.hook.display.DurabilityDisplayModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.special.CapacityBarHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class OvershieldBarModule extends CapacityBarHook.PersistentDataCapacityBar implements ModifierModule{
    public static final RecordLoadable<OvershieldBarModule> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(),
            LevelingInt.LOADABLE.directField(m -> m.capacity),
            OvershieldBarModule::new);

    private final LevelingInt capacity;
    public OvershieldBarModule(ResourceLocation key, LevelingInt capacity) {
        super(key);
        this.capacity = capacity;
    }

    public OvershieldBarModule(LevelingInt capacity) {
        this(ModifierManager.EMPTY, capacity);
    }
    private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<OvershieldBarModule>defaultHooks(ModifierHooks.CAPACITY_BAR);






    @Override
    public List<ModuleHook<?>> getDefaultHooks() {
        return DEFAULT_HOOKS;
    }


    @Override
    public int getCapacity(IToolStackView tool, ModifierEntry modifier) {
        return 40 + 15 * tool.getModifierLevel(Utils.overshield.get());
    }




    @Override
    public RecordLoadable<? extends ModifierModule> getLoader() {
        return LOADER;
    }
}
