package com.james.tinkerscalibration.event;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import slimeknights.mantle.Mantle;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mod.EventBusSubscriber(
        modid = "tinkerscalibration",
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class WarPickGlobalEvent {
    public static final Capability<IItemHandler> ITEM_HANDLER_CAPABILITY = ForgeCapabilities.ITEM_HANDLER;
    private static final ResourceLocation X = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_x");
    private static final ResourceLocation Y = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_y");
    private static final ResourceLocation Z = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_z");
    private static final ResourceLocation WORLD = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_dimension");
    private static final ResourceLocation VALID = new ResourceLocation(TinkersCalibration.MODID, "global_traveller_valid");
    private static final String UNLINK_SUCCEED = Mantle.makeDescriptionId("modifier", "global_traveller.unlink");
    private static final String LINK_SUCCEED = Mantle.makeDescriptionId("modifier", "global_traveller.link");

    @SubscribeEvent
    public static void onClick(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if(stack != ItemStack.EMPTY && stack.getItem() instanceof IModifiable && !player.isCreative())
        {
            ToolStack tool = ToolStack.from(stack);
            if(tool.getModifierLevel(Utils.globaltraveller.get()) > 0 && tool.getCurrentDurability() >= 10 && player.isCrouching() && !player.getCooldowns().isOnCooldown(stack.getItem()) && tool.hasTag(TinkerTags.Items.RANGED) && tool.hasTag(TinkerTags.Items.HARVEST))
            {
                if(!event.getLevel().isClientSide)
                {
                    Level world = event.getLevel();
                    BlockPos pos = event.getPos();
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
                    }
                }
            }
        }
    }
}
