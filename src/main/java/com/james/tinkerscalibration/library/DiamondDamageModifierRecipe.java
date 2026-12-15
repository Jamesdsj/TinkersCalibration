package com.james.tinkerscalibration.library;

import com.james.tinkerscalibration.Utils;
import com.james.tinkerscalibration.modifiers.compat.DiamondDamageModifier;
import lombok.Getter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.modifiers.ModifierRecipeLookup;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IncrementalModifierRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.IMutableTinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.data.ModifierIds;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class DiamondDamageModifierRecipe implements ITinkerStationRecipe {
    protected static final String KEY_MAX_LEVEL = TConstruct.makeTranslationKey("recipe", "modifier.max_level");
    private static final String KEY_VALIDATE_SLOTS = TConstruct.makeTranslationKey("recipe", "modifier.validate_slots");
    private static final RecipeResult<LazyToolStack> AT_CAPACITY = RecipeResult.failure("recipe.tinkerscalibration.diamond_damage.at_capacity");

    public static final RecordLoadable<DiamondDamageModifierRecipe> LOADER = RecordLoadable.create(
            ContextKey.ID.requiredField(),
            IngredientLoadable.DISALLOW_EMPTY.defaultField("tools", Ingredient.of(TinkerTags.Items.DURABILITY), true, r -> r.tools),
            IngredientLoadable.DISALLOW_EMPTY.requiredField("ingredient", r -> r.ingredient),
            IntLoadable.FROM_ONE.requiredField("restore_amount", r -> r.restoreAmount),
            DiamondDamageModifierRecipe::new);

    @Getter
    private final ResourceLocation id;
    private final Ingredient tools;
    private final Ingredient ingredient;
    private final int restoreAmount;

    @Internal
    protected DiamondDamageModifierRecipe(ResourceLocation id, Ingredient tools, Ingredient ingredient, int restoreAmount) {
        this.id = id;
        this.tools = tools;
        this.ingredient = ingredient;
        this.restoreAmount = restoreAmount;
        ModifierRecipeLookup.addRecipeModifier(null, Utils.diamond_damage);
    }


    @Override
    public boolean matches(ITinkerStationContainer inv, Level world) {
        if (!tools.test(inv.getTinkerableStack())) {
            return false;
        }
        // must find at least one slime, but multiple is fine, as is empty slots
        return IncrementalModifierRecipe.containsOnlyIngredient(inv, ingredient);
    }

    @Override
    public RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, RegistryAccess access) {
        ToolStack tool = inv.getTinkerable();
        DiamondDamageModifier diamond = (DiamondDamageModifier) Utils.diamond_damage.get();
        ModifierId diamondId = Utils.diamond_damage.getId();
        ModifierEntry entry = tool.getModifier(diamondId);
        if (tool.getUpgrades().getLevel(diamondId) > 0) {
            if (diamond.getShield(tool) >= diamond.getShieldCapacity(tool, entry) && tool.getModifierLevel(ModifierIds.diamond) > 0) {
                return RecipeResult.failure(Component.translatable(KEY_MAX_LEVEL, Component.translatable(Util.makeTranslationKey("modifier", ModifierIds.diamond)).withStyle(style -> style.withColor(0x8cf4e2)), 1));}
            else if(diamond.getShield(tool) >= diamond.getShieldCapacity(tool, entry)) {
                if(tool.getFreeSlots(SlotType.UPGRADE) > 0) {
                    tool.addModifier(ModifierIds.diamond, 1);
                    tool.getPersistentData().addSlots(SlotType.UPGRADE, -1);
                }
                else return RecipeResult.failure(Component.translatable(KEY_VALIDATE_SLOTS, SlotType.UPGRADE.getDisplayName()));
            }
            tool = tool.copy();

            int available = IncrementalModifierRecipe.getAvailableAmount(inv, ingredient, restoreAmount);
            diamond.setShield(tool, entry, available);

            if (tool.getModifierLevel(ModifierIds.diamond) == 0 && available - restoreAmount > diamond.getShieldCapacity(tool, entry)) {
                if(tool.getFreeSlots(SlotType.UPGRADE) > 0) {
                    tool.addModifier(ModifierIds.diamond, 1);
                    tool.getPersistentData().addSlots(SlotType.UPGRADE, -1);
                }
            }
            return ITinkerStationRecipe.success(tool, inv);
        } else {
            tool = tool.copy();
            if (tool.getModifierLevel(ModifierIds.diamond) == 0) {
                if(tool.getFreeSlots(SlotType.UPGRADE) > 0) {
                    tool.addModifier(ModifierIds.diamond, 1);
                    tool.getPersistentData().addSlots(SlotType.UPGRADE, -1);
                    return ITinkerStationRecipe.success(tool, inv);
                }
                else
                {
                    return RecipeResult.failure(Component.translatable(KEY_VALIDATE_SLOTS, SlotType.UPGRADE.getDisplayName()));
                }
            }
        }
        return RecipeResult.failure(Component.translatable(KEY_MAX_LEVEL, Component.translatable(Util.makeTranslationKey("modifier", ModifierIds.diamond)).withStyle(style -> style.withColor(0x8cf4e2)), 1));
    }

    @Override
    public void updateInputs(LazyToolStack result, IMutableTinkerStationContainer inv, boolean isServer) {
        ToolStack tool = inv.getTinkerable();
        int current = 0;
        DiamondDamageModifier diamond = (DiamondDamageModifier) Utils.diamond_damage.get();
        if (tool.getModifierLevel(diamond) != 0) {
            current = diamond.getShield(tool);
        }
        boolean addDiamond = tool.getModifierLevel(ModifierIds.diamond) == 0 && result.getTool().getModifierLevel(ModifierIds.diamond) > 0;
        int maxNeeded = diamond.getShield(result.getTool()) - current;
        IncrementalModifierRecipe.updateInputs(inv, ingredient, maxNeeded + (addDiamond ? restoreAmount : 0), restoreAmount, ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Utils.diamondSerializer.get();
    }
}
