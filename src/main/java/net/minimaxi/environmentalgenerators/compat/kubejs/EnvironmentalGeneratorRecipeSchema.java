package net.minimaxi.environmentalgenerators.compat.kubejs;

import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.*;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.List;

public interface EnvironmentalGeneratorRecipeSchema {

    RecipeKey<Integer> ENERGY = NumberComponent.NON_NEGATIVE_INT
            .key("energy", ComponentRole.OTHER);

    RecipeKey<List<Block>> BLOCKS = BlockComponent.BLOCK.instance()
            .asList()
            .key("blocks", ComponentRole.INPUT)
            .defaultOptional();

    RecipeKey<TagKey<Block>> TAG = TagKeyComponent.BLOCK
            .key("tag", ComponentRole.INPUT)
            .defaultOptional();

    RecipeKey<Float> DECAY_CHANCE = NumberComponent.floatRange(0.0F, 100.0F)
            .key("decayChance", ComponentRole.OTHER)
            .optional(0.0F);

    // [{ block: 'minecraft:water', weight: 50 }, ...]
    RecipeKey<List<List<CustomObjectRecipeComponent.Value>>> BECOMES = RecipeComponent.builder(
                    new CustomObjectRecipeComponent.Key("block", BlockComponent.BLOCK.instance()),
                    new CustomObjectRecipeComponent.Key("weight", NumberComponent.floatRange(0.0F, Float.MAX_VALUE)))
            .asList()
            .key("becomes", ComponentRole.OTHER)
            .defaultOptional();

    RecipeKey<Boolean> ONLY_FLUID_SOURCE_COUNTS = BooleanComponent.BOOLEAN
            .key("onlyFluidSourceCounts", ComponentRole.OTHER)
            .optional(true);

    RecipeSchema SCHEMA = new RecipeSchema(ENERGY, BLOCKS, TAG, DECAY_CHANCE, BECOMES, ONLY_FLUID_SOURCE_COUNTS)
            .constructor(ENERGY);
}