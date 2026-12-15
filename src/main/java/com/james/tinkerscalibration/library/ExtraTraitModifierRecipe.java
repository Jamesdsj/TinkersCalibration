package com.james.tinkerscalibration.library;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.Utils;
import com.james.tinkerscalibration.modifiers.ExtraTraitModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.field.LoadableField;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.ingredient.SizedIngredient;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.modifiers.ModifierRecipeLookup;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import slimeknights.tconstruct.library.recipe.modifiers.adding.ModifierRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import slimeknights.tconstruct.library.tools.nbt.*;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

import java.util.ArrayList;
import java.util.List;

import static slimeknights.tconstruct.library.tools.nbt.ToolStack.TAG_MODIFIERS;

public class ExtraTraitModifierRecipe implements ITinkerStationRecipe, IDisplayModifierRecipe {
    protected static final LoadableField<List<SizedIngredient>, ExtraTraitModifierRecipe> INPUTS_FIELD = SizedIngredient.LOADABLE.list(1).requiredField("inputs", r -> r.inputs);

    public static final RecordLoadable<ExtraTraitModifierRecipe> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(),
            INPUTS_FIELD,
            ExtraTraitModifierRecipe::new);

    private static final RecipeResult<LazyToolStack> ONLY_ONCE = RecipeResult.failure(TConstruct.makeTranslationKey("recipe", "extra_trait.only_once"));
    private static final RecipeResult<LazyToolStack> INVALID_PART = RecipeResult.failure(TConstruct.makeTranslationKey("recipe", "extra_trait.invalid_part"));
    private static final RecipeResult<LazyToolStack> UNMATCHED_PART = RecipeResult.failure(TConstruct.makeTranslationKey("recipe", "extra_trait.unmatched_part"));
    private static final RecipeResult<LazyToolStack> NO_NICROSIL = RecipeResult.failure(TConstruct.makeTranslationKey("recipe", "extra_trait.no_nicrosil"));

    private final ResourceLocation MATERIAL = new ResourceLocation(TinkersCalibration.MODID, "extra_trait_material");
    private final ResourceLocation STAT = new ResourceLocation(TinkersCalibration.MODID, "extra_trait_stat");

    public final ResourceLocation id;
    public final List<SizedIngredient> inputs;

    public ExtraTraitModifierRecipe(ResourceLocation id, List<SizedIngredient> inputs) {
        this.id = id;
        this.inputs = inputs;
        ModifierRecipeLookup.addRecipeModifier(null, Utils.extra_trait);
    }

    public static final String TAG_EXTRA_TRAIT = "extra_traits";

    @Override
    public boolean matches(ITinkerStationContainer inv, Level world) {
        ItemStack tinkerable = inv.getTinkerableStack();
        if (!tinkerable.isEmpty() && tinkerable.getItem() instanceof IModifiable) {
            ToolStack tool = ToolStack.from(tinkerable);
            return ModifierRecipe.checkMatch(inv, inputs) && tool.getModifierLevel(Utils.extra_trait.get()) > 0;
        }
        return false;
    }


    @Override
    public @NotNull RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, RegistryAccess access) {
        ItemStack part = null;
        ToolStack tool = inv.getTinkerable().copy();
        for (int i = 0; i < inv.getInputCount(); i++) {
            ItemStack stack = inv.getInput(i);
            if (stack.getItem() instanceof ToolPartItem) {
                part = stack;
            }
        }
        if (part != null) {
            inv.getTinkerableStack();
            IModifiable modifiable = (IModifiable) inv.getTinkerable().getItem();
            IToolPart toolPart = (ToolPartItem) part.getItem();
            List<IToolPart> parts = ToolPartsHook.parts(modifiable.getToolDefinition());
            if (!parts.contains(toolPart)) return INVALID_PART;
            List<Integer> index = new ArrayList<>();
            for (int i = 0; i < parts.size(); i++) {
                if (parts.get(i).equals(toolPart)) {
                    index.add(i);
                }
            }
            // 旧版数据迁移：旧版用布尔标记 + raw 数组保存剩余可用索引
            ExtraTraitModifier.migrateLegacyData(tool, inv.getTinkerable().getRestrictedNBT().get(TAG_EXTRA_TRAIT));
            int[] available = ExtraTraitModifier.getAvailableIndexes(tool);
            for (int slot : index) {
                if (!containsIndex(available, slot)) {
                    continue;
                }
                MaterialId material = IMaterialItem.getMaterialFromStack(part).getId();
                if (material.equals(new MaterialId("tconstruct", "nicrosil")))
                    return NO_NICROSIL;
                MaterialStatsId stats = toolPart.getStatType();
                ListTag materiallist = tool.getPersistentData().getList(MATERIAL, Tag.TAG_STRING);
                ListTag statlist = tool.getPersistentData().getList(STAT, Tag.TAG_STRING);
                materiallist.add(StringTag.valueOf(material.toString()));
                statlist.add(StringTag.valueOf(stats.toString()));
                tool.getPersistentData().put(MATERIAL, materiallist);
                tool.getPersistentData().put(STAT, statlist);
                // 记录已消耗槽位，之后由 ExtraTraitModifier.addRawData 幂等重算 raw 可用索引
                ExtraTraitModifier.markConsumed(tool.getPersistentData(), slot);
                tool.rebuildStats();
                // 即便 rebuildStats 因数据未加载提前返回，也保证 raw 数组与最新状态同步
                tool.getRestrictedNBT().put(TAG_EXTRA_TRAIT, new IntArrayTag(ExtraTraitModifier.getAvailableIndexes(tool)));
                return ITinkerStationRecipe.success(tool, inv);
            }
        }
        return UNMATCHED_PART;
    }


    private static boolean containsIndex(int[] array, int index) {
        for (int value : array) {
            if (value == index) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Utils.extraTraitSerializer.get();
    }

    /* JEI 展示 */

    private ModifierEntry displayResult;
    private List<ItemStack> displayTools;
    private List<ItemStack> displayResultTools;

    @Override
    public ResourceLocation getRecipeId() {
        return id;
    }

    @Override
    public ModifierEntry getDisplayResult() {
        if (displayResult == null) {
            displayResult = new ModifierEntry(Utils.extra_trait, 1);
        }
        return displayResult;
    }

    @Override
    public int getInputCount() {
        return inputs.size();
    }

    @Override
    public List<ItemStack> getDisplayItems(int slot) {
        if (slot >= 0 && slot < inputs.size()) {
            return inputs.get(slot).getMatchingStacks();
        }
        return List.of();
    }

    /**
     * 构建 JEI 展示用的工具列表：取所有可改造工具，并尽量放入镍铬合金材料，
     * 这样展示出的工具确实拥有刻印所需的 extra_trait 特性。
     */
    private List<ItemStack> getDisplayTools() {
        if (displayTools == null) {
            List<ItemStack> tools = new ArrayList<>();
            if (MaterialRegistry.isFullyLoaded()) {
                IMaterial nicrosil = MaterialRegistry.getMaterial(new MaterialId("tconstruct", "nicrosil"));
                if (nicrosil != IMaterial.UNKNOWN) {
                    MaterialVariant variant = MaterialVariant.of(nicrosil);
                    RegistryHelper.getTagValueStream(BuiltInRegistries.ITEM, TinkerTags.Items.MODIFIABLE).forEach(item -> {
                        if (item instanceof IModifiable modifiable) {
                            ItemStack stack = ToolBuildHandler.createSingleMaterial(modifiable, variant);
                            if (!stack.isEmpty()) {
                                tools.add(stack);
                            }
                        }
                    });
                }
            }
            if (tools.isEmpty()) {
                // 材料数据尚未加载时的兜底：仅展示可改造工具图标
                RegistryHelper.getTagValueStream(BuiltInRegistries.ITEM, TinkerTags.Items.MODIFIABLE).forEach(item -> {
                    if (item instanceof IModifiableDisplay display) {
                        tools.add(IModifiableDisplay.getDisplayStack(display.asItem()));
                    }
                });
            }
            displayTools = tools;
        }
        return displayTools;
    }

    @Override
    public List<ItemStack> getToolWithoutModifier() {
        return getDisplayTools();
    }

    @Override
    public List<ItemStack> getToolWithModifier() {
        if (displayResultTools == null) {
            displayResultTools = getDisplayTools().stream().map(ItemStack::copy).toList();
        }
        return displayResultTools;
    }

    @Override
    public boolean isTool(ItemStack check) {
        return check.getItem() instanceof IModifiable;
    }

    @Override
    public RecipeResult<ItemStack> onFocused(ItemStack focus) {
        if (!(focus.getItem() instanceof IModifiable)) {
            return RecipeResult.pass();
        }
        ToolStack tool = ToolStack.from(focus);
        if (tool.getModifierLevel(Utils.extra_trait.get()) <= 0) {
            return RecipeResult.failure(Component.translatable(TConstruct.makeTranslationKey("recipe", "extra_trait.requires_nicrosil")));
        }
        return RecipeResult.success(tool.copyStack(focus));
    }

}