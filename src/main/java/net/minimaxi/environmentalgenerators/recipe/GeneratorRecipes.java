package net.minimaxi.environmentalgenerators.recipe;

import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.*;

public final class GeneratorRecipes {
    public record Entry(int energy, float decayChance, List<GeneratorRecipe.Conversion> becomes, double becomesTotal) {

        public Entry(int energy, float decayChance, List<GeneratorRecipe.Conversion> becomes) {
            this(energy, decayChance, becomes, sum(becomes));
        }

        private static double sum(List<GeneratorRecipe.Conversion> list) {
            double total = 0.0F;
            for (GeneratorRecipe.Conversion c : list) total += c.weight();
            return total;
        }

        @Nullable
        public Block pickReplacement(RandomSource random) {
            if (becomes.isEmpty() || becomesTotal <= 0.0F) return null;

            double roll = random.nextDouble() * becomesTotal;
            double cumulative = 0.0F;
            for (GeneratorRecipe.Conversion c : becomes) {
                cumulative += c.weight();
                if (roll < cumulative) return c.block();
            }
            return becomes.getLast().block();
        }
    }

    private record TagEntry(TagKey<Block> tag, Entry entry) {}

    private static RecipeManager cachedFor;
    private static Map<Block, Entry> blockCache = Map.of();
    private static List<TagEntry> tagCache = List.of();

    private GeneratorRecipes() {}

    @Nullable
    public static Entry getEntry(Level level, BlockState state) {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedFor) {
            Map<Block, Entry> blocks = new HashMap<>();
            List<TagEntry> tags = new ArrayList<>();

            List<RecipeHolder<GeneratorRecipe>> recipes =
                    new ArrayList<>(manager.getAllRecipesFor(ModRecipes.GENERATOR_TYPE.get()));
            recipes.sort(Comparator.comparing((RecipeHolder<GeneratorRecipe> h) -> h.id()));

            for (RecipeHolder<GeneratorRecipe> holder : recipes) {
                GeneratorRecipe recipe = holder.value();
                Entry entry = new Entry(recipe.energy(), recipe.decayChance(), recipe.becomes());
                recipe.blocksOrTag().ifLeft(list -> {
                    for (Block block : list) {
                        blocks.merge(block, entry, (old, neu) ->
                                neu.energy() > old.energy() ? neu : old);
                    }
                });
                recipe.blocksOrTag().ifRight(tag -> tags.add(new TagEntry(tag, entry)));
            }
            blockCache = blocks;
            tagCache = tags;
            cachedFor = manager;
        }

        Entry direct = blockCache.get(state.getBlock());
        if (direct != null) return direct;

        Entry best = null;
        for (TagEntry te : tagCache) {
            if (state.is(te.tag()) && (best == null || te.entry().energy() > best.energy())) {
                best = te.entry();
            }
        }
        return best;
    }
}