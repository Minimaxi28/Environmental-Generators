package net.minimaxi.environmentalgenerators.recipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, EnvironmentalGenerators.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, EnvironmentalGenerators.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<GeneratorRecipe>> GENERATOR_TYPE =
            TYPES.register("generator", () -> RecipeType.simple(
                    ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "generator")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GeneratorRecipe>> GENERATOR_SERIALIZER =
            SERIALIZERS.register("generator", GeneratorRecipe.Serializer::new);

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        SERIALIZERS.register(modBus);
    }
}