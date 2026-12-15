package com.james.tinkerscalibration.library;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.Utils;
import com.james.tinkerscalibration.contents.TinkersCalibrationItems;
import com.james.tinkerscalibration.modifiers.SpaghettiModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.modifiers.ModifierRecipeLookup;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IncrementalModifierRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.IMutableTinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Arrays;
import java.util.List;

public class SpaghettiModifierRecipe implements ITinkerStationRecipe, IDisplayModifierRecipe {
  public static final RecordLoadable<SpaghettiModifierRecipe> LOADER = RecordLoadable.create(
    ContextKey.ID.requiredField(),
    IngredientLoadable.DISALLOW_EMPTY.requiredField("ingredient", r -> r.ingredient),
    IntLoadable.FROM_ONE.requiredField("restore_amount", r -> r.restoreAmount),
    SpaghettiModifierRecipe::new);


  private final ResourceLocation id;
  private final Ingredient ingredient;
  private final int restoreAmount;

  public SpaghettiModifierRecipe(ResourceLocation id, Ingredient ingredient, int restoreAmount) {
    this.id = id;
    this.ingredient = ingredient;
    this.restoreAmount = restoreAmount;
    ModifierRecipeLookup.addRecipeModifier(null, Utils.spaghetti);
  }
  private final ResourceLocation KEY = new ResourceLocation(TinkersCalibration.MODID, "spaghetti");

  @Override
  public boolean matches(ITinkerStationContainer inv, Level world) {
    if (!inv.getTinkerableStack().is(TinkersCalibrationItems.SPAGHETTI.get())) {
      return false;
    }
    // must find at least one slime, but multiple is fine, as is empty slots
    return IncrementalModifierRecipe.containsOnlyIngredient(inv, ingredient);
  }


  @Override
  public @NotNull RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, RegistryAccess access) {
    ToolStack tool = inv.getTinkerable();
    SpaghettiModifier spaghetti = (SpaghettiModifier) Utils.spaghetti.get();
    ModifierId spaghettiId = Utils.spaghetti.getId();
    ModifierEntry entry = tool.getModifier(spaghettiId);
    if (tool.getModifiers().getLevel(spaghettiId) > 0) {

      tool = tool.copy();
    } else {
      return RecipeResult.pass();
    }
    int available = IncrementalModifierRecipe.getAvailableAmount(inv, ingredient, restoreAmount);
    if(available > 640 && available < 1000 && entry.getLevel() == 1)
    {
      tool.addModifier(spaghettiId, 1);
      tool.addModifier(Utils.spaghetti2.getId(), 1);
      tool.getPersistentData().putInt(KEY, 100);
    }
    else if(available >= 1000 && entry.getLevel() == 2)
    {
      tool.addModifier(spaghettiId, 1);
      tool.addModifier(Utils.spaghetti3.getId(), 1);
      tool.getPersistentData().putInt(KEY, 100);
    }
    else if(available > 640 && available < 1000 && entry.getLevel() == 2)
    {
      return RecipeResult.pass();
    }
    else if(available >= 1000 && entry.getLevel() == 3)
    {
      return RecipeResult.pass();
    }
    else if(available > 640 && available < 1000 && entry.getLevel() == 3)
    {
      return RecipeResult.pass();
    }
    else {
      if (entry.getLevel() > 0 && spaghetti.getUses(tool) >= 100) {
        return RecipeResult.pass();
      }
      tool.getPersistentData().putInt(KEY, Math.min(available + spaghetti.getUses(tool), 100));
    }
    return ITinkerStationRecipe.success(tool, inv);
  }

  @Override
  public void updateInputs(LazyToolStack result, IMutableTinkerStationContainer inv, boolean isServer) {
    ToolStack tool = inv.getTinkerable();
    int current = 0;
    SpaghettiModifier spaghetti = (SpaghettiModifier) Utils.spaghetti.get();
    if (tool.getModifierLevel(spaghetti) != 0) {
      current = spaghetti.getUses(tool);
    }
    if(result.getTool().getModifierLevel(spaghetti.getId()) > tool.getModifierLevel(spaghetti)) {
      IncrementalModifierRecipe.updateInputs(inv, ingredient, 1, restoreAmount, ItemStack.EMPTY);
    }
    int maxNeeded = spaghetti.getUses(result.getTool()) - current;
    IncrementalModifierRecipe.updateInputs(inv, ingredient, maxNeeded, restoreAmount, ItemStack.EMPTY);
  }


  @Override
  public ResourceLocation getId() {
    return this.id;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return Utils.spaghettiSerializer.get();
  }

  /* JEI 展示 */

  private ModifierEntry displayResult;
  private List<ItemStack> displayTools;
  private List<ItemStack> displayResultTools;

  private boolean isSauceUpgrade() {
    return restoreAmount > 640 && restoreAmount < 1000;
  }

  private boolean isMeatUpgrade() {
    return restoreAmount >= 1000;
  }

  private int getResultLevel() {
    if (isMeatUpgrade()) {
      return 3;
    }
    if (isSauceUpgrade()) {
      return 2;
    }
    return 1;
  }

  /**
   * 构建 JEI 展示用的意大利面工具，按等级写入对应的隐藏等级修饰符与食用次数。
   */
  private ItemStack buildDisplayTool(int level, int uses) {
    Item item = TinkersCalibrationItems.SPAGHETTI.get();
    if (!(item instanceof IModifiable modifiable)) {
      return ItemStack.EMPTY;
    }
    ToolStack tool = ToolStack.createTool(item, modifiable.getToolDefinition(), MaterialNBT.EMPTY);
    if (level > 1) {
      tool.addModifier(Utils.spaghetti.getId(), 1);
      tool.addModifier(Utils.spaghetti2.getId(), 1);
    }
    if (level > 2) {
      tool.addModifier(Utils.spaghetti.getId(), 1);
      tool.addModifier(Utils.spaghetti3.getId(), 1);
    }
    tool.getPersistentData().putInt(KEY, uses);
    return tool.createStack();
  }

  @Override
  public ResourceLocation getRecipeId() {
    return id;
  }

  @Override
  public ModifierEntry getDisplayResult() {
    if (displayResult == null) {
      displayResult = new ModifierEntry(Utils.spaghetti, getResultLevel());
    }
    return displayResult;
  }

  @Override
  public Component getVariant() {
    if (isMeatUpgrade()) {
      return Component.translatable("recipe.tconstruct.spaghetti.meat");
    }
    if (isSauceUpgrade()) {
      return Component.translatable("recipe.tconstruct.spaghetti.sauce");
    }
    return Component.translatable("recipe.tconstruct.spaghetti.restore");
  }

  @Override
  public int getInputCount() {
    return 1;
  }

  @Override
  public List<ItemStack> getDisplayItems(int slot) {
    if (slot == 0) {
      return Arrays.asList(ingredient.getItems());
    }
    return List.of();
  }

  private List<ItemStack> getDisplayTools() {
    if (displayTools == null) {
      if (isMeatUpgrade()) {
        displayTools = List.of(buildDisplayTool(2, 100));
      } else if (isSauceUpgrade()) {
        displayTools = List.of(buildDisplayTool(1, 100));
      } else {
        // 小麦用于恢复食用次数，输入展示一个缺少少量次数的状态
        int missing = Math.min(restoreAmount, 100);
        displayTools = List.of(buildDisplayTool(1, 100 - missing));
      }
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
      if (isMeatUpgrade()) {
        displayResultTools = List.of(buildDisplayTool(3, 100));
      } else if (isSauceUpgrade()) {
        displayResultTools = List.of(buildDisplayTool(2, 100));
      } else {
        displayResultTools = List.of(buildDisplayTool(1, 100));
      }
    }
    return displayResultTools;
  }

  @Override
  public boolean isTool(ItemStack check) {
    return check.is(TinkersCalibrationItems.SPAGHETTI.get());
  }

  @Override
  public RecipeResult<ItemStack> onFocused(ItemStack focus) {
    if (!(focus.getItem() instanceof IModifiable)) {
      return RecipeResult.pass();
    }
    ToolStack tool = ToolStack.from(focus);
    int level = tool.getModifierLevel(Utils.spaghetti.get());
    if (level <= 0) {
      return RecipeResult.failure(Component.translatable("recipe.tconstruct.spaghetti.requires_spaghetti"));
    }
    if (isMeatUpgrade()) {
      if (level != 2) {
        return RecipeResult.failure(Component.translatable("recipe.tconstruct.spaghetti.requires_level", 2));
      }
      tool = tool.copy();
      tool.addModifier(Utils.spaghetti.getId(), 1);
      tool.addModifier(Utils.spaghetti3.getId(), 1);
      tool.getPersistentData().putInt(KEY, 100);
      return RecipeResult.success(tool.copyStack(focus));
    }
    if (isSauceUpgrade()) {
      if (level != 1) {
        return RecipeResult.failure(Component.translatable("recipe.tconstruct.spaghetti.requires_level", 1));
      }
      tool = tool.copy();
      tool.addModifier(Utils.spaghetti.getId(), 1);
      tool.addModifier(Utils.spaghetti2.getId(), 1);
      tool.getPersistentData().putInt(KEY, 100);
      return RecipeResult.success(tool.copyStack(focus));
    }
    // 小麦：仅恢复食用次数
    int uses = tool.getPersistentData().getInt(KEY);
    if (uses >= 100) {
      return RecipeResult.failure(Component.translatable("recipe.tconstruct.spaghetti.full"));
    }
    tool = tool.copy();
    tool.getPersistentData().putInt(KEY, Math.min(uses + restoreAmount, 100));
    return RecipeResult.success(tool.copyStack(focus));
  }

}