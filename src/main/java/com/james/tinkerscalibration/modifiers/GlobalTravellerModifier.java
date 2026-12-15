package com.james.tinkerscalibration.modifiers;

import com.google.common.base.MoreObjects;
import com.james.tinkerscalibration.TinkersCalibration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.Mantle;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.BlockInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileLaunchModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.tools.TinkerTools;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class GlobalTravellerModifier extends Modifier implements TooltipModifierHook, BlockInteractionModifierHook, ProcessLootModifierHook, ProjectileLaunchModifierHook, InventoryTickModifierHook {
    public static final Capability<IItemHandler> ITEM_HANDLER_CAPABILITY = ForgeCapabilities.ITEM_HANDLER;
    private final ResourceLocation X = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_x");
    private final ResourceLocation Y = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_y");
    private final ResourceLocation Z = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_z");
    private final ResourceLocation WORLD = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_dimension");
    private final ResourceLocation VALID = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_valid");
    private static final Component GLOBAL_POS = TConstruct.makeTranslation("modifier", "global_traveller.pos");
    private static final String UNLINK_SUCCEED = Mantle.makeDescriptionId("modifier", "global_traveller.unlink");
    private static final String LINK_SUCCEED = Mantle.makeDescriptionId("modifier", "global_traveller.link");

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP, ModifierHooks.BLOCK_INTERACT, ModifierHooks.PROCESS_LOOT, ModifierHooks.PROJECTILE_LAUNCH, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public int getPriority() {
        return 10;
    }

    @Override
    public @NotNull InteractionResult afterBlockUse(IToolStackView tool, ModifierEntry modifier, UseOnContext context, InteractionSource source) {
        if (source == InteractionSource.RIGHT_CLICK && tool.getCurrentDurability() >= 10 && context.getPlayer() != null && context.getPlayer().isCrouching() || tool.hasTag(TinkerTags.Items.RANGED) && source == InteractionSource.LEFT_CLICK && tool.getCurrentDurability() >= 10 && context.getPlayer() != null && context.getPlayer().isCrouching() || tool.getItem().toString().equals(TinkerTools.warPick.get().toString()) && source == InteractionSource.LEFT_CLICK && tool.getCurrentDurability() >= 10 && context.getPlayer() != null && context.getPlayer().isCrouching()) {
            Player player = context.getPlayer();
            if (!player.getCommandSenderWorld().isClientSide) {
                Level world = context.getLevel();
                BlockPos pos = context.getClickedPos();
                BlockEntity block = world.getBlockEntity(pos);
                if (block != null && block.getCapability(ITEM_HANDLER_CAPABILITY).isPresent()) {
                    ModDataNBT persistentData = tool.getPersistentData();
                    if (persistentData.contains(X, 3) && persistentData.contains(Y, 3) && persistentData.contains(Z, 3) && persistentData.contains(WORLD, 8)) {
                        if (persistentData.getInt(X) == pos.getX() && persistentData.getInt(Y) == pos.getY() && persistentData.getInt(Z) == pos.getZ() && persistentData.getString(WORLD).equals(world.dimension().location().toString())) {
                            persistentData.remove(X);
                            persistentData.remove(Y);
                            persistentData.remove(Z);
                            persistentData.remove(WORLD);
                            persistentData.remove(VALID);
                            player.displayClientMessage(Component.translatable(UNLINK_SUCCEED, pos.toShortString(), world.dimension().location().toString()), true);
                        } else {
                            persistentData.putInt(X, pos.getX());
                            persistentData.putInt(Y, pos.getY());
                            persistentData.putInt(Z, pos.getZ());
                            persistentData.putString(WORLD, world.dimension().location().toString());
                            persistentData.putBoolean(VALID, true);
                            player.displayClientMessage(Component.translatable(LINK_SUCCEED, pos.toShortString(), world.dimension().location().toString()), true);
                        }
                    } else {
                        persistentData.putInt(X, pos.getX());
                        persistentData.putInt(Y, pos.getY());
                        persistentData.putInt(Z, pos.getZ());
                        persistentData.putString(WORLD, world.dimension().location().toString());
                        persistentData.putBoolean(VALID, true);
                        player.displayClientMessage(Component.translatable(LINK_SUCCEED, pos.toShortString(), world.dimension().location().toString()), true);
                    }
                    player.getCooldowns().addCooldown(tool.getItem(), 40);
                    ToolDamageUtil.damageAnimated(tool, 5, player);
                    return InteractionResult.sidedSuccess(player.getCommandSenderWorld().isClientSide);
                }
            }

        }
        return InteractionResult.PASS;
    }

    @Override
    public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot, LootContext context) {
        ModDataNBT persistentData = tool.getPersistentData();
        if (hasBinding(persistentData)) {
            BlockPos pos = new BlockPos(persistentData.getInt(X), persistentData.getInt(Y), persistentData.getInt(Z));
            ResourceLocation dimensionId = ResourceLocation.tryParse(persistentData.getString(WORLD));
            if (dimensionId == null) {
                return;
            }
            ServerLevel level = context.getLevel().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dimensionId));
            if (level != null) {
                BlockEntity block = level.getBlockEntity(pos);
                if (block != null) {
                    IItemHandler inventory = block.getCapability(ITEM_HANDLER_CAPABILITY).orElse(null);
                    if (inventory != null) {
                        List<ItemStack> leftover = new ArrayList<>();
                        for (ItemStack stack : generatedLoot) {
                            ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), false);
                            if (!remainder.isEmpty()) {
                                leftover.add(remainder);
                            }
                        }
                        generatedLoot.clear();
                        generatedLoot.addAll(leftover);
                    }
                }
            }
        }
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide || !(holder instanceof ServerPlayer player) || holder.tickCount % 20 != 0) {
            return;
        }
        ModDataNBT persistentData = tool.getPersistentData();
        if (!hasBinding(persistentData)) {
            if (persistentData.contains(VALID)) {
                persistentData.remove(VALID);
                player.containerMenu.broadcastChanges();
            }
            return;
        }
        Boolean valid = checkBoundContainer(world.getServer(), persistentData);
        if (valid == null) {
            return;
        }
        if (!persistentData.contains(VALID) || persistentData.getBoolean(VALID) != valid) {
            persistentData.putBoolean(VALID, valid);
            player.containerMenu.broadcastChanges();
        }
    }

    private boolean hasBinding(ModDataNBT persistentData) {
        return persistentData.contains(X, 3) && persistentData.contains(Y, 3) && persistentData.contains(Z, 3) && persistentData.contains(WORLD, 8);
    }

    @Nullable
    private Boolean checkBoundContainer(@Nullable MinecraftServer server, ModDataNBT persistentData) {
        if (server == null) {
            return null;
        }
        ResourceLocation dimensionId = ResourceLocation.tryParse(persistentData.getString(WORLD));
        if (dimensionId == null) {
            return Boolean.FALSE;
        }
        ServerLevel level = server.getLevel(ResourceKey.create(Registries.DIMENSION, dimensionId));
        if (level == null) {
            return Boolean.FALSE;
        }
        BlockPos pos = new BlockPos(persistentData.getInt(X), persistentData.getInt(Y), persistentData.getInt(Z));
        if (!level.isLoaded(pos)) {
            // The target chunk is unloaded, so keep the last known state until it loads again
            return null;
        }
        BlockEntity block = level.getBlockEntity(pos);
        if (block == null) {
            return Boolean.FALSE;
        }
        return block.getCapability(ITEM_HANDLER_CAPABILITY).isPresent();
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, slimeknights.mantle.client.TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        ModDataNBT persistentData = tool.getPersistentData();
        if (player != null) {
            if (hasBinding(persistentData)) {
                BlockPos pos = new BlockPos(persistentData.getInt(X), persistentData.getInt(Y), persistentData.getInt(Z));
                String dimensionName = persistentData.getString(WORLD);
                Level world = player.getCommandSenderWorld();
                boolean sameDimension = world.dimension().location().toString().equals(dimensionName);
                tooltip.add(Component.literal(MoreObjects.toStringHelper("").add("X", pos.getX()).add(" Y", pos.getY()).add(" Z", pos.getZ()).toString()).append(" ").append(dimensionName).append(" ").append(GLOBAL_POS).withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
                boolean valid;
                if (sameDimension && world.isLoaded(pos)) {
                    BlockEntity block = world.getBlockEntity(pos);
                    valid = block != null && block.getCapability(ITEM_HANDLER_CAPABILITY).isPresent();
                } else if (persistentData.contains(VALID)) {
                    valid = persistentData.getBoolean(VALID);
                } else {
                    // Older bindings were created from a valid container; assume valid until the server checks them
                    valid = true;
                }
                if (valid) {
                    tooltip.add(Component.translatable(sameDimension ? "modifier.tinkerscalibration.global.valid" : "modifier.tinkerscalibration.global.valid_other").withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
                } else {
                    tooltip.add(Component.translatable("modifier.tinkerscalibration.global.invalid").withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
                }
            } else {
                tooltip.add(Component.translatable("modifier.tinkerscalibration.global.none").withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
            }
        }
    }

    @Override
    public void onProjectileLaunch(IToolStackView tool, ModifierEntry modifier, LivingEntity shooter, Projectile projectile, @org.jetbrains.annotations.Nullable AbstractArrow arrow, ModDataNBT persistentData, boolean primary) {
        persistentData.putInt(X, tool.getPersistentData().getInt(X));
        persistentData.putInt(Y, tool.getPersistentData().getInt(Y));
        persistentData.putInt(Z, tool.getPersistentData().getInt(Z));
        persistentData.putString(WORLD, tool.getPersistentData().getString(WORLD));
    }
}/*@Override
public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, slimeknights.mantle.client.TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
    ModDataNBT persistentData = tool.getPersistentData();
    if (Minecraft.getInstance().getSingleplayerServer() != null) {
        if (persistentData.contains(X, 3) && persistentData.contains(Y, 3) && persistentData.contains(Z, 3)) {
            BlockPos pos = new BlockPos(persistentData.getInt(X), persistentData.getInt(Y), persistentData.getInt(Z));
            ServerLevel level = Minecraft.getInstance().getSingleplayerServer().getLevel(ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation(persistentData.getString(WORLD))));
            if (level != null) {
                BlockEntity block = level.getBlockEntity(pos);
                tooltip.add(Component.translatable(MoreObjects.toStringHelper("").add("X", pos.getX()).add(" Y", pos.getY()).add(" Z", pos.getZ()).toString()).append(" ").append(persistentData.getString(WORLD)).append(" ").append(GLOBAL_POS).withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
                if (block != null) { // && block.getCapability(ITEM_HANDLER_CAPABILITY).isPresent()
                    tooltip.add(Component.translatable("modifier.tinkerscalibration.global.valid").withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
                } else {
                    tooltip.add(Component.translatable("modifier.tinkerscalibration.global.invalid").withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
                }
            }
        }
        else {
            tooltip.add(Component.translatable("modifier.tinkerscalibration.global.none").withStyle(style -> style.withColor(TextColor.fromRgb(0xE29AEC))));
        }
    }
}
*/
