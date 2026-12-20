package com.james.tinkerscalibration.contents;

import com.james.tinkerscalibration.TinkersCalibration;
import com.james.tinkerscalibration.TinkersCalibrationToolDefinition;
import com.james.tinkerscalibration.item.SpaghettiItem;
import com.james.tinkerscalibration.library.DummyMaterialItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.item.TooltipItem;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.tools.part.PartCastItem;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

import java.util.function.Consumer;
import java.util.function.Supplier;

import static slimeknights.tconstruct.tools.TinkerToolParts.plating;

public class TinkersCalibrationItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TinkersCalibration.MODID);
    public static final ItemDeferredRegisterExtension ITEME = new ItemDeferredRegisterExtension(TinkersCalibration.MODID);

    public static BlockItem registerItemBlock(Block block) {
        return new BlockItem(block, new Item.Properties());
    }
    private static final Item.Properties ToolItem = new Item.Properties().stacksTo(1);
    private static final Item.Properties CastItem = new Item.Properties().stacksTo(64);
    private static final Item.Properties Item = new Item.Properties().stacksTo(64);

    public static RegistryObject<Item> fiberglass = ITEMS.register("fiberglass", TinkersCalibrationItems::register);
    public static RegistryObject<Item> mangobberslime_ingot = ITEMS.register("mangobberslime_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> lindsteel_ingot = ITEMS.register("lindsteel_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> fazelle_ingot = ITEMS.register("fazelle_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> titanium_ingot = ITEMS.register("titanium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> mandite_ingot = ITEMS.register("mandite_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> soulgold_ingot = ITEMS.register("soulgold_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> emperorslime_ingot = ITEMS.register("emperorslime_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> jazz_ingot = ITEMS.register("jazz_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> stellarium_ingot = ITEMS.register("stellarium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> immersed_silver_ingot = ITEMS.register("immersed_silver_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> inert_witherium_ingot = ITEMS.register("inert_witherium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> witherium_ingot = ITEMS.register("witherium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> halleium_ingot = ITEMS.register("halleium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> hothium_ingot = ITEMS.register("hothium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> oraclium_ingot = ITEMS.register("oraclium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> chromium_ingot = ITEMS.register("chromium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> steamium_ingot = ITEMS.register("steamium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> grain_ingot = ITEMS.register("grain_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> mushroom_iron_ingot = ITEMS.register("mushroom_iron_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> rabbit_iron_ingot = ITEMS.register("rabbit_iron_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> beetroot_iron_ingot = ITEMS.register("beetroot_iron_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> magiga_ingot = ITEMS.register("magiga_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> tonium_ingot = ITEMS.register("tonium_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> gravity_ingot = ITEMS.register("gravity_ingot", TinkersCalibrationItems::register);
    public static RegistryObject<Item> alumite_ingot = ITEMS.register("alumite_ingot", TinkersCalibrationItems::register);
    //public static RegistryObject<Item> brokenice = ITEMS.register("brokenice", TinkersCalibrationItems::register);
    public static RegistryObject<Item> corundum = ITEMS.register("corundum", TinkersCalibrationItems::register);
    public static RegistryObject<Item> prehnite = ITEMS.register("prehnite_crystal", TinkersCalibrationItems::register);
    public static RegistryObject<Item> spinel = ITEMS.register("spinel", TinkersCalibrationItems::register);
    public static RegistryObject<Item> lizanite = ITEMS.register("lizanite_crystal", TinkersCalibrationItems::register);
    public static RegistryObject<Item> tourmaline = ITEMS.register("tourmaline", TinkersCalibrationItems::register);
    //public static RegistryObject<Item> moonstone = ITEMS.register("moonstone", TinkersCalibrationItems::register);
    public static RegistryObject<Item> vibrating_crystal = ITEMS.register("vibrating_crystal", TinkersCalibrationItems::register);

    public static RegistryObject<Item> stellarium_nugget = ITEMS.register("stellarium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> gravity_nugget = ITEMS.register("gravity_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> immersed_silver_nugget = ITEMS.register("immersed_silver_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> inert_witherium_nugget = ITEMS.register("inert_witherium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> witherium_nugget = ITEMS.register("witherium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> halleium_nugget = ITEMS.register("halleium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> alumite_nugget = ITEMS.register("alumite_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> hothium_nugget = ITEMS.register("hothium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> oraclium_nugget = ITEMS.register("oraclium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> chromium_nugget = ITEMS.register("chromium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> steamium_nugget = ITEMS.register("steamium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> magiga_nugget = ITEMS.register("magiga_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> tonium_nugget = ITEMS.register("tonium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> mushroom_iron_nugget = ITEMS.register("mushroom_iron_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> rabbit_iron_nugget = ITEMS.register("rabbit_iron_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> beetroot_iron_nugget = ITEMS.register("beetroot_iron_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> hymon = ITEMS.register("hymon", TinkersCalibrationItems::register);
    public static RegistryObject<Item> mangobberslime_nugget = ITEMS.register("mangobberslime_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> lindsteel_nugget = ITEMS.register("lindsteel_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> fazelle_nugget = ITEMS.register("fazelle_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> titanium_nugget = ITEMS.register("titanium_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> mandite_nugget = ITEMS.register("mandite_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> soulgold_nugget = ITEMS.register("soulgold_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> emperorslime_nugget = ITEMS.register("emperorslime_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> jazz_nugget = ITEMS.register("jazz_nugget", TinkersCalibrationItems::register);
    public static RegistryObject<Item> glass_silk = ITEMS.register("glass_silk", TinkersCalibrationItems::register);
    public static RegistryObject<Item> hymon_scrap = ITEMS.register("hymon_scrap", TinkersCalibrationItems::register);
    public static RegistryObject<Item> ocean_compound = ITEMS.register("ocean_compound", TinkersCalibrationItems::register);
    public static RegistryObject<Item> bamboo_steel = ITEMS.register("bamboo_steel", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_titanium = ITEMS.register("raw_titanium", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_stellarium = ITEMS.register("raw_stellarium", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_immersed_silver = ITEMS.register("raw_immersed_silver", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_inert_witherium = ITEMS.register("raw_inert_witherium", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_chromium = ITEMS.register("raw_chromium", TinkersCalibrationItems::register);
    // public static RegistryObject<Item> raw_altairium = ITEMS.register("raw_altairium", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_hothium = ITEMS.register("raw_hothium", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_magiga = ITEMS.register("raw_magiga", TinkersCalibrationItems::register);
    public static RegistryObject<Item> raw_tonium = ITEMS.register("raw_tonium", TinkersCalibrationItems::register);
    public static RegistryObject<Item> refined_quartz = ITEMS.register("refinedquartz", TinkersCalibrationItems::register);
    public static RegistryObject<Item> mending_moss = ITEMS.register("mending_moss", TinkersCalibrationItems::register);
    public static RegistryObject<Item> moss_ball = ITEMS.register("moss_ball", TinkersCalibrationItems::register);
    public static RegistryObject<Item> breashell = ITEMS.register("breashell", TinkersCalibrationItems::register);
    public static RegistryObject<Item> emperorslime_block = ITEMS.register("emperorslime_block", () -> registerItemBlock(TinkersCalibrationBlocks.emperorslime_block.get()));
    public static RegistryObject<Item> lindsteel_block = ITEMS.register("lindsteel_block", () -> registerItemBlock(TinkersCalibrationBlocks.lindsteel_block.get()));
    public static RegistryObject<Item> fazelle_block = ITEMS.register("fazelle_block", () -> registerItemBlock(TinkersCalibrationBlocks.fazelle_block.get()));
    public static RegistryObject<Item> titanium_block = ITEMS.register("titanium_block", () -> registerItemBlock(TinkersCalibrationBlocks.titanium_block.get()));
    public static RegistryObject<Item> jazz_block = ITEMS.register("jazz_block", () -> registerItemBlock(TinkersCalibrationBlocks.jazz_block.get()));
    public static RegistryObject<Item> soulgold_block = ITEMS.register("soulgold_block", () -> registerItemBlock(TinkersCalibrationBlocks.soulgold_block.get()));
    public static RegistryObject<Item> mandite_block = ITEMS.register("mandite_block", () -> registerItemBlock(TinkersCalibrationBlocks.mandite_block.get()));
    public static RegistryObject<Item> titanium_ore = ITEMS.register("titanium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.titanium_ore.get()));
    public static RegistryObject<Item> deepslate_titanium_ore = ITEMS.register("deepslate_titanium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_titanium_ore.get()));
    public static RegistryObject<Item> inert_witherium_ore = ITEMS.register("inert_witherium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.inert_witherium_ore.get()));
    public static RegistryObject<Item> chromium_ore = ITEMS.register("chromium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.chromium_ore.get()));
    public static RegistryObject<Item> stellarium_ore = ITEMS.register("stellarium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.stellarium_ore.get()));
    public static RegistryObject<Item> immersed_silver_ore = ITEMS.register("immersed_silver_ore", () -> registerItemBlock(TinkersCalibrationBlocks.immersed_silver_ore.get()));
    public static RegistryObject<Item> hothium_ore = ITEMS.register("hothium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.hothium_ore.get()));
    public static RegistryObject<Item> magiga_ore = ITEMS.register("magiga_ore", () -> registerItemBlock(TinkersCalibrationBlocks.magiga_ore.get()));
    public static RegistryObject<Item> tonium_ore = ITEMS.register("tonium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.tonium_ore.get()));
    public static RegistryObject<Item> deepslate_stellarium_ore = ITEMS.register("deepslate_stellarium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_stellarium_ore.get()));
    public static RegistryObject<Item> deepslate_immersed_silver_ore = ITEMS.register("deepslate_immersed_silver_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_immersed_silver_ore.get()));
    public static RegistryObject<Item> deepslate_hothium_ore = ITEMS.register("deepslate_hothium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_hothium_ore.get()));
    public static RegistryObject<Item> deepslate_magiga_ore = ITEMS.register("deepslate_magiga_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_magiga_ore.get()));
    public static RegistryObject<Item> deepslate_tonium_ore = ITEMS.register("deepslate_tonium_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_tonium_ore.get()));
    public static RegistryObject<Item> stellarium_block = ITEMS.register("stellarium_block", () -> registerItemBlock(TinkersCalibrationBlocks.stellarium_block.get()));
    public static RegistryObject<Item> immersed_silver_block = ITEMS.register("immersed_silver_block", () -> registerItemBlock(TinkersCalibrationBlocks.immersed_silver_block.get()));
    public static RegistryObject<Item> inert_witherium_block = ITEMS.register("inert_witherium_block", () -> registerItemBlock(TinkersCalibrationBlocks.inert_witherium_block.get()));
    public static RegistryObject<Item> halleium_block = ITEMS.register("halleium_block", () -> registerItemBlock(TinkersCalibrationBlocks.halleium_block.get()));
    public static RegistryObject<Item> hothium_block = ITEMS.register("hothium_block", () -> registerItemBlock(TinkersCalibrationBlocks.hothium_block.get()));
    public static RegistryObject<Item> steamium_block = ITEMS.register("steamium_block", () -> registerItemBlock(TinkersCalibrationBlocks.steamium_block.get()));
    public static RegistryObject<Item> magiga_block = ITEMS.register("magiga_block", () -> registerItemBlock(TinkersCalibrationBlocks.magiga_block.get()));
    public static RegistryObject<Item> tonium_block = ITEMS.register("tonium_block", () -> registerItemBlock(TinkersCalibrationBlocks.tonium_block.get()));
    public static RegistryObject<Item> oraclium_block = ITEMS.register("oraclium_block", () -> registerItemBlock(TinkersCalibrationBlocks.oraclium_block.get()));
    public static RegistryObject<Item> chromium_block = ITEMS.register("chromium_block", () -> registerItemBlock(TinkersCalibrationBlocks.chromium_block.get()));
    public static RegistryObject<Item> witherium_block = ITEMS.register("witherium_block", () -> registerItemBlock(TinkersCalibrationBlocks.witherium_block.get()));
    public static RegistryObject<Item> alumite_block = ITEMS.register("alumite_block", () -> registerItemBlock(TinkersCalibrationBlocks.alumite_block.get()));
    public static RegistryObject<Item> corundum_block = ITEMS.register("corundum_block", () -> registerItemBlock(TinkersCalibrationBlocks.corundum_block.get()));
    //public static RegistryObject<Item> pyrophyllite_block = ITEMS.register("pyrophyllite_block", () -> registerItemBlock(TinkersCalibrationBlocks.pyrophyllite_block.get()));
    public static RegistryObject<Item> spinel_block = ITEMS.register("spinel_block", () -> registerItemBlock(TinkersCalibrationBlocks.spinel_block.get()));
    public static RegistryObject<Item> tourmaline_block = ITEMS.register("tourmaline_block", () -> registerItemBlock(TinkersCalibrationBlocks.tourmaline_block.get()));
    //public static RegistryObject<Item> sunstone_block = ITEMS.register("sunstone_block", () -> registerItemBlock(TinkersCalibrationBlocks.sunstone_block.get()));
    //public static RegistryObject<Item> moonstone_block = ITEMS.register("moonstone_block", () -> registerItemBlock(TinkersCalibrationBlocks.moonstone_block.get()));
    public static RegistryObject<Item> vibrating_crystal_block = ITEMS.register("vibrating_crystal_block", () -> registerItemBlock(TinkersCalibrationBlocks.vibrating_crystal_block.get()));
    public static RegistryObject<Item> iceland_spar_block = ITEMS.register("iceland_spar_block", () -> registerItemBlock(TinkersCalibrationBlocks.iceland_spar_block.get()));
    public static RegistryObject<Item> topaz_block = ITEMS.register("topaz_block", () -> registerItemBlock(TinkersCalibrationBlocks.topaz_block.get()));
    public static RegistryObject<Item> lizanite_block = ITEMS.register("lizanite_block", () -> registerItemBlock(TinkersCalibrationBlocks.lizanite_block.get()));
    public static RegistryObject<Item> prehnite_block = ITEMS.register("prehnite_block", () -> registerItemBlock(TinkersCalibrationBlocks.prehnite_block.get()));

    public static RegistryObject<Item> corundum_ore = ITEMS.register("corundum_ore", () -> registerItemBlock(TinkersCalibrationBlocks.corundum_ore.get()));
    //public static RegistryObject<Item> pyrophyllite_ore = ITEMS.register("pyrophyllite_ore", () -> registerItemBlock(TinkersCalibrationBlocks.pyrophyllite_ore.get()));
    public static RegistryObject<Item> spinel_ore = ITEMS.register("spinel_ore", () -> registerItemBlock(TinkersCalibrationBlocks.spinel_ore.get()));
   public static RegistryObject<Item> tourmaline_ore = ITEMS.register("tourmaline_ore", () -> registerItemBlock(TinkersCalibrationBlocks.tourmaline_ore.get()));
    //public static RegistryObject<Item> sunstone_ore = ITEMS.register("sunstone_ore", () -> registerItemBlock(TinkersCalibrationBlocks.sunstone_ore.get()));
    //public static RegistryObject<Item> moonstone_ore = ITEMS.register("moonstone_ore", () -> registerItemBlock(TinkersCalibrationBlocks.moonstone_ore.get()));
    public static RegistryObject<Item> vibrating_crystal_ore = ITEMS.register("vibrating_crystal_ore", () -> registerItemBlock(TinkersCalibrationBlocks.vibrating_crystal_ore.get()));
    public static RegistryObject<Item> deepslate_corundum_ore = ITEMS.register("deepslate_corundum_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_corundum_ore.get()));
    //public static RegistryObject<Item> deepslate_pyrophyllite_ore = ITEMS.register("deepslate_pyrophyllite_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_pyrophyllite_ore.get()));
    public static RegistryObject<Item> deepslate_spinel_ore = ITEMS.register("deepslate_spinel_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_spinel_ore.get()));
    public static RegistryObject<Item> deepslate_tourmaline_ore = ITEMS.register("deepslate_tourmaline_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_tourmaline_ore.get()));
    //public static RegistryObject<Item> deepslate_sunstone_ore = ITEMS.register("deepslate_sunstone_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_sunstone_ore.get()));
    //public static RegistryObject<Item> deepslate_moonstone_ore = ITEMS.register("deepslate_moonstone_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_moonstone_ore.get()));
    public static RegistryObject<Item> deepslate_vibrating_crystal_ore = ITEMS.register("deepslate_vibrating_crystal_ore", () -> registerItemBlock(TinkersCalibrationBlocks.deepslate_vibrating_crystal_ore.get()));

    public static final RegistryObject<ModifiableItem> CUTLASS = ITEMS.register("cutlass", () -> new ModifiableItem(ToolItem, TinkersCalibrationToolDefinition.Cutlass));
    public static final RegistryObject<SpaghettiItem> SPAGHETTI = ITEMS.register("moms_spaghetti", () -> new SpaghettiItem(ToolItem, TinkersCalibrationToolDefinition.Spaghetti));
    public static final RegistryObject<ToolPartItem> BENT_BLADE = ITEMS.register("bent_blade", () -> new ToolPartItem(ToolItem, HeadMaterialStats.ID));
    public static final RegistryObject<TooltipItem> DRY_COLD_NOODLES = ITEMS.register("dry_cold_noodles", () -> new TooltipItem(ToolItem));
    public static final RegistryObject<TooltipItem> WET_SOFT_NOODLES = ITEMS.register("wet_soft_noodles", () -> new TooltipItem(ToolItem));
    public static final RegistryObject<TooltipItem> HARD_WHEAT_ROD = ITEMS.register("hard_wheat_rod", () -> new TooltipItem(ToolItem));
    public static final RegistryObject<PartCastItem> bent_blade_cast = ITEMS.register("bent_blade_cast", () -> new PartCastItem(CastItem, BENT_BLADE));
    public static final RegistryObject<PartCastItem> bent_blade_red_sand_cast = ITEMS.register("bent_blade_red_sand_cast", () -> new PartCastItem(CastItem, BENT_BLADE));
    public static final RegistryObject<PartCastItem> bent_blade_sand_cast = ITEMS.register("bent_blade_sand_cast", () -> new PartCastItem(CastItem, BENT_BLADE));
    public static RegistryObject<Item> queens_slime_reinforcement = ITEMS.register("queens_slime_reinforcement", TinkersCalibrationItems::register);
    public static final EnumObject<ArmorItem.Type, DummyMaterialItem> dummyPlatingBamboo = ITEME.registerEnum(ArmorItem.Type.values(), "plating_dummy_bamboo", type -> new DummyMaterialItem(Item));

    public static Item register() {
        return new Item(new Item.Properties());
    }

    public static final SynchronizedDeferredRegister<CreativeModeTab> CREATIVE_TABS = SynchronizedDeferredRegister.create(Registries.CREATIVE_MODE_TAB, TConstruct.MOD_ID);

    public static final RegistryObject<CreativeModeTab> tab = CREATIVE_TABS.register(
            "tinkerscalibration", () -> CreativeModeTab.builder().title(TConstruct.makeTranslation("itemGroup", "tinkerscalibration"))
                    .icon(() -> new ItemStack(TinkersCalibrationItems.fiberglass.get()))
                    .displayItems(TinkersCalibrationItems::addTabItems)
                    .withTabsBefore(TinkerToolParts.tabToolParts.getId())
                    .build());

    private static void addTabItems(CreativeModeTab.ItemDisplayParameters itemDisplayParameters, CreativeModeTab.Output output) {

        output.accept(mangobberslime_ingot.get());
        output.accept(lindsteel_ingot.get());
        output.accept(fazelle_ingot.get());
        output.accept(titanium_ingot.get());
        output.accept(mandite_ingot.get());
        output.accept(soulgold_ingot.get());
        output.accept(emperorslime_ingot.get());
        output.accept(jazz_ingot.get());
        output.accept(stellarium_ingot.get());
        output.accept(immersed_silver_ingot.get());
        output.accept(inert_witherium_ingot.get());
        output.accept(witherium_ingot.get());
        output.accept(halleium_ingot.get());
        output.accept(hothium_ingot.get());
        output.accept(oraclium_ingot.get());
        output.accept(chromium_ingot.get());
        output.accept(steamium_ingot.get());
        output.accept(grain_ingot.get());
        output.accept(beetroot_iron_ingot.get());
        output.accept(mushroom_iron_ingot.get());
        output.accept(rabbit_iron_ingot.get());
        output.accept(magiga_ingot.get());
        output.accept(tonium_ingot.get());
        output.accept(gravity_ingot.get());
        output.accept(alumite_ingot.get());
        output.accept(corundum.get());
        output.accept(prehnite.get());
        output.accept(spinel.get());
        output.accept(lizanite.get());
        output.accept(tourmaline.get());
        output.accept(vibrating_crystal.get());
        output.accept(stellarium_nugget.get());
        output.accept(gravity_nugget.get());
        output.accept(immersed_silver_nugget.get());
        output.accept(inert_witherium_nugget.get());
        output.accept(witherium_nugget.get());
        output.accept(halleium_nugget.get());
        output.accept(alumite_nugget.get());
        output.accept(hothium_nugget.get());
        output.accept(oraclium_nugget.get());
        output.accept(chromium_nugget.get());
        output.accept(steamium_nugget.get());
        output.accept(beetroot_iron_nugget.get());
        output.accept(mushroom_iron_nugget.get());
        output.accept(rabbit_iron_nugget.get());
        output.accept(magiga_nugget.get());
        output.accept(tonium_nugget.get());
        output.accept(hymon.get());
        output.accept(mangobberslime_nugget.get());
        output.accept(lindsteel_nugget.get());
        output.accept(fazelle_nugget.get());
        output.accept(titanium_nugget.get());
        output.accept(mandite_nugget.get());
        output.accept(soulgold_nugget.get());
        output.accept(emperorslime_nugget.get());
        output.accept(jazz_nugget.get());
        output.accept(glass_silk.get());
        output.accept(hymon_scrap.get());
        output.accept(ocean_compound.get());
        output.accept(bamboo_steel.get());
        output.accept(raw_titanium.get());
        output.accept(raw_stellarium.get());
        output.accept(raw_immersed_silver.get());
        output.accept(raw_inert_witherium.get());
        output.accept(raw_chromium.get());
        output.accept(raw_hothium.get());
        output.accept(raw_magiga.get());
        output.accept(raw_tonium.get());
        output.accept(refined_quartz.get());
        output.accept(mending_moss.get());
        output.accept(moss_ball.get());
        output.accept(breashell.get());
        output.accept(emperorslime_block.get());
        output.accept(lindsteel_block.get());
        output.accept(fazelle_block.get());
        output.accept(titanium_block.get());
        output.accept(jazz_block.get());
        output.accept(mandite_block.get());
        output.accept(soulgold_block.get());
        output.accept(titanium_ore.get());
        output.accept(deepslate_titanium_ore.get());
        output.accept(inert_witherium_ore.get());
        output.accept(chromium_ore.get());
        output.accept(stellarium_ore.get());
        output.accept(immersed_silver_ore.get());
        output.accept(hothium_ore.get());
        output.accept(magiga_ore.get());
        output.accept(tonium_ore.get());
        output.accept(deepslate_stellarium_ore.get());
        output.accept(deepslate_immersed_silver_ore.get());
        output.accept(deepslate_hothium_ore.get());
        output.accept(deepslate_magiga_ore.get());
        output.accept(deepslate_tonium_ore.get());
        output.accept(stellarium_block.get());
        output.accept(immersed_silver_block.get());
        output.accept(inert_witherium_block.get());
        output.accept(halleium_block.get());
        output.accept(hothium_block.get());
        output.accept(steamium_block.get());
        output.accept(magiga_block.get());
        output.accept(tonium_block.get());
        output.accept(oraclium_block.get());
        output.accept(chromium_block.get());
        output.accept(witherium_block.get());
        output.accept(alumite_block.get());
        output.accept(corundum_block.get());
        output.accept(spinel_block.get());
        output.accept(tourmaline_block.get());
        output.accept(vibrating_crystal_block.get());
        output.accept(iceland_spar_block.get());
        output.accept(topaz_block.get());
        output.accept(lizanite_block.get());
        output.accept(prehnite_block.get());
        output.accept(corundum_ore.get());
        output.accept(spinel_ore.get());
        output.accept(tourmaline_ore.get());
        output.accept(vibrating_crystal_ore.get());
        output.accept(deepslate_corundum_ore.get());
        output.accept(deepslate_spinel_ore.get());
        output.accept(deepslate_tourmaline_ore.get());
        output.accept(deepslate_vibrating_crystal_ore.get());
        Consumer<ItemStack> outputTool = output::accept;
        Consumer<ItemStack> outputPart = output::accept;
        acceptTool(outputTool, CUTLASS);
        acceptTool(outputTool, SPAGHETTI);
        acceptPart(outputPart, BENT_BLADE);

        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            output.accept(dummyPlatingBamboo.get(type));
            plating.get(type).addVariants(outputPart, "");
        }
        output.accept(DRY_COLD_NOODLES.get());
        output.accept(WET_SOFT_NOODLES.get());
        output.accept(HARD_WHEAT_ROD.get());
        output.accept(bent_blade_cast.get());
        output.accept(bent_blade_red_sand_cast.get());
        output.accept(bent_blade_sand_cast.get());
        output.accept(queens_slime_reinforcement.get());
        output.accept(fiberglass.get());
    }
    private static void acceptTool(Consumer<ItemStack> output, Supplier<? extends IModifiable> tool) {
        ToolBuildHandler.addVariants(output, tool.get(), "");
    }
    private static void acceptPart(Consumer<ItemStack> output, Supplier<? extends IMaterialItem> item) {
        item.get().addVariants(output, "");
    }
}