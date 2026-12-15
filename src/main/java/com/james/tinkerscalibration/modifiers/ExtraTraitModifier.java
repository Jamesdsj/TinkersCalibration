package com.james.tinkerscalibration.modifiers;

import com.james.tinkerscalibration.TinkersCalibration;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierTraitHook;
import slimeknights.tconstruct.library.modifiers.hook.build.RawDataModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IModDataView;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.utils.RestrictedCompoundTag;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ExtraTraitModifier extends Modifier implements RawDataModifierHook, ModifierTraitHook {
    /** 旧版本用来标记 raw 数组已初始化的布尔键，仅用于旧存档迁移 */
    private static final ResourceLocation LEGACY_KEY = new ResourceLocation(TinkersCalibration.MODID, "extra_trait");
    /** 已消耗（已使用过配方）的 nicrosil 槽位索引，持久保存，不随 rebuildStats 重置 */
    public static final ResourceLocation CONSUMED = new ResourceLocation(TinkersCalibration.MODID, "extra_trait_consumed");
    private static final ResourceLocation MATERIAL = new ResourceLocation(TinkersCalibration.MODID, "extra_trait_material");
    private static final ResourceLocation STAT = new ResourceLocation(TinkersCalibration.MODID, "extra_trait_stat");
    private static final ResourceLocation NICROSIL = new ResourceLocation("tconstruct", "nicrosil");
    public static final String TAG_EXTRA_TRAIT = "extra_traits";
    public static final String TAG_DONE_EXTRA_TRAIT = "extra_traits_done";

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.RAW_DATA, ModifierHooks.MODIFIER_TRAITS);
    }

    /** 读取已消耗的槽位索引 */
    public static int[] getConsumed(IModDataView data) {
        Tag tag = data.get(CONSUMED);
        if (tag instanceof IntArrayTag arrayTag) {
            return arrayTag.getAsIntArray();
        }
        return new int[0];
    }

    /** 标记某个槽位的 nicrosil 已被额外材料配方消耗 */
    public static void markConsumed(ModDataNBT data, int index) {
        int[] consumed = getConsumed(data);
        if (!contains(consumed, index)) {
            int[] updated = new int[consumed.length + 1];
            System.arraycopy(consumed, 0, updated, 0, consumed.length);
            updated[consumed.length] = index;
            data.put(CONSUMED, new IntArrayTag(updated));
        }
    }

    /** 计算当前仍可使用的 nicrosil 槽位索引：当前材料为 nicrosil 且尚未被消耗 */
    public static int[] getAvailableIndexes(IToolContext tool) {
        int[] consumed = getConsumed(tool.getPersistentData());
        List<Integer> available = new ArrayList<>();
        for (int i = 0; i < tool.getMaterials().size(); i++) {
            if (isNicrosil(tool, i) && !contains(consumed, i)) {
                available.add(i);
            }
        }
        return toIntArray(available);
    }

    /** 判断工具是否带有 extra_trait 相关数据（新版 CONSUMED、旧版 KEY 或 raw 数组） */
    public static boolean hasState(IToolStackView tool, @Nullable Tag rawTag) {
        IModDataView data = tool.getPersistentData();
        return data.contains(CONSUMED) || data.getBoolean(LEGACY_KEY) || rawTag instanceof IntArrayTag;
    }

    /** 读取已消耗的槽位索引；旧版数据按旧 raw 数组反推，不修改工具数据 */
    public static int[] resolveConsumed(IToolStackView tool, @Nullable Tag legacyRaw) {
        IModDataView data = tool.getPersistentData();
        if (data.contains(CONSUMED)) {
            return getConsumed(data);
        }
        if (data.getBoolean(LEGACY_KEY)) {
            return getLegacyConsumed(tool, legacyRaw);
        }
        return new int[0];
    }

    /** 将已消耗槽位写入持久数据，并清除旧版布尔标记 */
    public static void setConsumed(ModDataNBT data, int[] consumed) {
        data.put(CONSUMED, new IntArrayTag(consumed));
        data.remove(LEGACY_KEY);
    }

    /** 清理 extra_trait 的全部 raw 与持久化数据 */
    public static void clearState(ModDataNBT data, RestrictedCompoundTag tag) {
        tag.remove(TAG_EXTRA_TRAIT);
        data.remove(CONSUMED);
        data.remove(LEGACY_KEY);
        data.remove(MATERIAL);
        data.remove(STAT);
    }

    /**
     * 迁移旧版数据：旧版使用布尔 KEY 表示已初始化，raw extra_traits 中保存剩余可用索引。
     * 新版改为持久记录已消耗索引，这里把“当前是 nicrosil 但不在旧 raw 数组中”的槽位视为已消耗。
     */
    public static void migrateLegacyData(IToolStackView tool, @Nullable Tag legacyRaw) {
        ModDataNBT data = tool.getPersistentData();
        if (!data.contains(CONSUMED) && data.getBoolean(LEGACY_KEY)) {
            data.put(CONSUMED, new IntArrayTag(getLegacyConsumed(tool, legacyRaw)));
        }
        if (data.contains(LEGACY_KEY)) {
            data.remove(LEGACY_KEY);
        }
    }

    /** 由旧版剩余可用索引反推已消耗槽位：当前是 nicrosil 但不在旧 raw 数组中的槽位 */
    private static int[] getLegacyConsumed(IToolStackView tool, @Nullable Tag legacyRaw) {
        int[] legacyAvailable = legacyRaw instanceof IntArrayTag arrayTag ? arrayTag.getAsIntArray() : new int[0];
        List<Integer> consumed = new ArrayList<>();
        for (int i = 0; i < tool.getMaterials().size(); i++) {
            if (isNicrosil(tool, i) && !contains(legacyAvailable, i)) {
                consumed.add(i);
            }
        }
        return toIntArray(consumed);
    }

    private static int[] toIntArray(List<Integer> list) {
        int[] result = new int[list.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = list.get(i);
        }
        return result;
    }

    private static boolean isNicrosil(IToolContext tool, int index) {
        return tool.getMaterial(index).getId().equals(NICROSIL);
    }

    private static boolean contains(int[] array, int value) {
        for (int i : array) {
            if (i == value) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void addRawData(IToolStackView tool, ModifierEntry modifier, RestrictedCompoundTag tag) {
        // 旧数据迁移需要先读取旧的 raw 数组
        migrateLegacyData(tool, tag.get(TAG_EXTRA_TRAIT));
        // 每次重建都按当前材料与已消耗记录幂等重算，换部件后索引不会过期
        tag.put(TAG_EXTRA_TRAIT, new IntArrayTag(getAvailableIndexes(tool)));
    }

    @Override
    public void removeRawData(IToolStackView tool, Modifier modifier, RestrictedCompoundTag tag) {
        clearState(tool.getPersistentData(), tag);
    }

    @Override
    public void addTraits(IToolContext context, ModifierEntry modifier, TraitBuilder builder, boolean firstEncounter) {
        if (!firstEncounter) return;
        IModDataView persistentData = context.getPersistentData();
        if (persistentData.contains(MATERIAL)) {
            ListTag materialList = persistentData.getList(MATERIAL, Tag.TAG_STRING);
            ListTag stringList = persistentData.getList(STAT, Tag.TAG_STRING);
            for (int i = 0; i < materialList.size(); i++) {
                MaterialId material = MaterialId.tryParse(materialList.getString(i));
                MaterialStatsId stat = new MaterialStatsId(new ResourceLocation(stringList.getString(i)));
                if (material != null) {
                    List<ModifierEntry> modifiers = MaterialRegistry.getInstance().getTraits(material, stat);
                    builder.add(modifiers);
                }
            }
        }
    }
}
