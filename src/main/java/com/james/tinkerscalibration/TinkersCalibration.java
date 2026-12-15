package com.james.tinkerscalibration;

import com.james.tinkerscalibration.contents.*;
import com.james.tinkerscalibration.hud.RangedDrawHud;
import com.james.tinkerscalibration.integration.BlueSkiesIntegration;
import com.james.tinkerscalibration.integration.MNAIntegration;
import com.james.tinkerscalibration.hud.OvershieldHud;
import com.james.tinkerscalibration.library.TinkersCalibrationLootModifiers;
import com.james.tinkerscalibration.modules.*;
import com.james.tinkerscalibration.tiers.*;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.*;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.registries.RegisterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;

import java.util.ArrayList;
import java.util.List;

@Mod(Utils.MOD_ID)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class TinkersCalibration {
    public static final Logger logger = LogManager.getLogger("tinkerscalibration");

    @SuppressWarnings("removal")
    public TinkersCalibration() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);
        bus.addListener(this::setup);
        bus.addListener(this::clientSetup);
        bus.addListener(this::registerSerializers);
        TinkersCalibrationModule.initRegisters();
        TinkersCalibrationFluids.FLUIDS.register(bus);
        TinkersCalibrationBlocks.BLOCKS.register(bus);
        TinkersCalibrationItems.ITEMS.register(bus);
        TinkersCalibrationItems.ITEME.register(bus);
        TinkersCalibrationItems.CREATIVE_TABS.register(bus);
        bus.register(new TinkersCalibrationWorldFeatures());
        Utils.MODIFIERS.register(bus);
        Utils.PARTICLE_TYPES.register(bus);
        Utils.MOB_EFFECTS.register(bus);
        if(ModList.get().isLoaded("tinkers_thinking")) {
            TinkersCalibrationLootModifiers.init(bus);
            logger.info("Found Tinkers' Thinking, spaghetti initializing……");
        }
        Utils.RECIPE_SERIALIZERS.register(bus);
        TinkersCalibrationArmorModifiers.Init();
    }
    @SubscribeEvent
    public void registerSerializers(RegisterEvent event) {
        if (event.getRegistryKey() == Registries.RECIPE_SERIALIZER) {
            ModifierModule.LOADER.register(new ResourceLocation(Utils.MOD_ID, "hydrophilous_projectile"), HydrophilousProjectileModule.LOADER);
            ModifierModule.LOADER.register(new ResourceLocation(Utils.MOD_ID, "dimensional_stat"), DimensionalStatModule.LOADER);
            ModifierModule.LOADER.register(new ResourceLocation(Utils.MOD_ID, "overshield_module"), OvershieldModule.LOADER);
            ModifierModule.LOADER.register(new ResourceLocation(Utils.MOD_ID, "overshield_bar"), OvershieldBarModule.LOADER);

        }
    }

            @SubscribeEvent
    public static void registerGUIOverlays(RegisterGuiOverlaysEvent event)
    {
        event.registerAboveAll("shield", OvershieldHud.HUD_SHIELD);
    }
    private void setup(final FMLCommonSetupEvent event) {
        boolean pe = ModList.get().isLoaded("projecte");
        if (pe) {
            logger.info("Found ProjectE, integration initializing……");
            registerTier(RedMatterTier.instance, MODID, "redmatter");
            registerTier(DarkMatterTier.instance, MODID, "darkmatter");
        }
        boolean gb = ModList.get().isLoaded("gobber2");
        if(!gb) {
            registerTier(FakeGobberTier.instance, GOBBERID, "overworld_gobber");
            registerTier(FakeNetherGobberTier.instance, GOBBERID, "nether_gobber");
            registerTier(FakeEndGobberTier.instance, GOBBERID, "end_gobber");
        }
        boolean bs = ModList.get().isLoaded("blue_skies");
        if (bs) {
            BlueSkiesIntegration.Init();
            logger.info("Found Blue Skies, integration initializing……");
        }
        boolean mn = ModList.get().isLoaded("mna");
        if (mn) {
            MNAIntegration.Init();
            logger.info("Found Mana and Artifice, integration initializing……");
        }
        boolean tw = ModList.get().isLoaded("twilightforest");
        if (tw) {
            TinkersCalibrationArmorModifiers.InitT();
            logger.info("Found Twilight Forest, armor integration initializing……");
        }
        boolean un = ModList.get().isLoaded("upgradednetherite");
        if (un) {
            TinkersCalibrationArmorModifiers.InitN();
            logger.info("Found Upgraded Netherite, armor integration initializing……");
        }
    }
    @SubscribeEvent
    static void gatherData(final GatherDataEvent event) {
        RegistrySetBuilder registrySetBuilder = new RegistrySetBuilder();
        TinkersCalibrationWorldFeaturesProvider.register(registrySetBuilder);
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        boolean server = event.includeServer();
        generator.addProvider(server, new TinkersCalibrationModifierProvider(packOutput));
    }
    @SubscribeEvent
    public static void addGobberPack(AddPackFindersEvent event) {
        IModFileInfo modFileInfo = ModList.get().getModFileById(MODID);
        if (modFileInfo == null) {
            return;
        }
        IModFile modFile = modFileInfo.getFile();
        if(ModList.get().isLoaded("gobber2")) {
            event.addRepositorySource(consumer -> {
                Pack pack = Pack.readMetaAndCreate(new ResourceLocation(MODID, "gobber_trim").toString(), Component.literal("Gobber Trim"), true, id -> new FilePackResources(id, modFile, "gobber_trim"), PackType.CLIENT_RESOURCES, Pack.Position.TOP, PackSource.BUILT_IN);
                if (pack != null) {
                    consumer.accept(pack);
                }
            });
        }
    }

    @SubscribeEvent
    public static void addManyullynPack(AddPackFindersEvent event) {
        IModFileInfo modFileInfo = ModList.get().getModFileById(MODID);
        if (modFileInfo == null) {
            return;
        }
        IModFile modFile = modFileInfo.getFile();
            event.addRepositorySource(consumer -> {
                Pack pack = Pack.readMetaAndCreate(new ResourceLocation(MODID, "manyullyn_redirect").toString(), Component.literal("Manyullyn Redirect"), true, id -> new FilePackResources(id, modFile, "manyullyn_redirect"), PackType.CLIENT_RESOURCES, Pack.Position.TOP, PackSource.BUILT_IN);
                if (pack != null) {
                    consumer.accept(pack);
                }
            });

    }
    private void clientSetup(final FMLClientSetupEvent event)
    {
        MinecraftForge.EVENT_BUS.register(new RangedDrawHud());
    }
    private static final Logger LOGGER = LogManager.getLogger();
    public static final String MODID = "tinkerscalibration";
    public static final String GOBBERID = "gobber2";

    public void registerTier(Tier instance, String id, String name) {
        if (!TierSortingRegistry.isTierSorted(instance)) {
            if (!TierSortingRegistry.getSortedTiers().isEmpty()) {
                TierSortingRegistry.registerTier(instance, new ResourceLocation(id + ":" + name), List.of(TierSortingRegistry.getSortedTiers().get(TierSortingRegistry.getSortedTiers().size())), List.of());
            } else {
                TierSortingRegistry.registerTier(instance, new ResourceLocation(id + ":" + name), List.of(Tiers.NETHERITE), List.of());
            }
        }
    }
        public static Logger getLogger() {
        return LOGGER;
    }
    @SubscribeEvent
    public void onServerAboutToStart(final ServerAboutToStartEvent event) {
        Registry<StructureProcessorList> processorListRegistry = event.getServer()
                .registryAccess()
                .registry(Registries.PROCESSOR_LIST)
                .orElseThrow(() -> new IllegalStateException("Processor list registry not found!"));

        StructureProcessor replaceBlackstoneProcessor = new RuleProcessor(List.of(
                new ProcessorRule(
                        new RandomBlockMatchTest(Blocks.BLACKSTONE, 0.05F),
                        AlwaysTrueTest.INSTANCE,
                        TinkersCalibrationBlocks.chromium_ore.get().defaultBlockState()
                )
        ));
        addProcessorToVanillaList(
                new ResourceLocation("minecraft", "treasure_rooms"),
                replaceBlackstoneProcessor,
                processorListRegistry
        );
}

    /**
     * 向指定的 vanilla 处理器列表中添加一个新的处理器
     */
    private static void addProcessorToVanillaList(ResourceLocation listId,
                                                  StructureProcessor processorToAdd,
                                                  Registry<StructureProcessorList> registry) {
        registry.getOptional(listId).ifPresent(processorList -> {
            // 原有 list 是不可变的，创建新的可变副本
            List<StructureProcessor> newList = new ArrayList<>(processorList.list());
            newList.add(processorToAdd);

            // 直接替换私有字段（需要 Access Transformer 将 list 字段变为 public）
            processorList.list = newList;
        });
    }
}