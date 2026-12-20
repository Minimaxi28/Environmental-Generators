package net.minimaxi.environmentalgenerators;

import java.util.ArrayList;
import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ModConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final int MAX_TIER = 4;

    private static final int[] AREA_DEFAULTS = {1, 2, 3, 4};
    private static final List<ModConfigSpec.IntValue> AREA_SIZE = new ArrayList<>();

    private static final int[] GENERATION_TICK_RATE_DEFAULTS = {120, 60, 30, 15};
    private static final List<ModConfigSpec.IntValue> GENERATION_TICK_RATE_TIER_OUTPUT = new ArrayList<>();

    private static final int[] ENERGY_STORAGE_DEFAULTS = {10000, 20000, 40000, 80000};
    private static final List<ModConfigSpec.IntValue> ENERGY_STORAGE = new ArrayList<>();

    static {
        BUILDER.comment("areaSize = size of the area in which the builder will use the blocks to generate power, centered on the generator.  1 = 3x3x3; 2 = 5x5x5");
        BUILDER.comment("generationTickRate = generator will produce every x ticks.");
        BUILDER.comment("energyStorage = size of the energy storage in FE.");
        for (int tier = 1; tier <= MAX_TIER; tier++) {
            BUILDER.push("environmental_generator_t" + tier);
            AREA_SIZE.add(BUILDER
                    .defineInRange("areaSize", AREA_DEFAULTS[tier - 1], 0, 16));
            GENERATION_TICK_RATE_TIER_OUTPUT.add(BUILDER
                    .defineInRange("generationTickRate", GENERATION_TICK_RATE_DEFAULTS[tier - 1], 1, Integer.MAX_VALUE));
            ENERGY_STORAGE.add(BUILDER
                    .defineInRange("energyStorage", ENERGY_STORAGE_DEFAULTS[tier - 1], 1, Integer.MAX_VALUE));
            BUILDER.pop();
        }
    }

    public static int getAreaSizeForTier(int tier) {
        return AREA_SIZE.get(tier - 1).get();
    }

    public static int getGenerationTickRateForTier(int tier) {
        return GENERATION_TICK_RATE_TIER_OUTPUT.get(tier - 1).get();
    }

    public static int getEnergyStorageForTier(int tier) {
        return ENERGY_STORAGE.get(tier - 1).get();
    }

    static final ModConfigSpec SPEC = BUILDER.build();
}