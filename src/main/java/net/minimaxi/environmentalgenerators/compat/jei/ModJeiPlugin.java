package net.minimaxi.environmentalgenerators.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;
import net.minimaxi.environmentalgenerators.recipe.GeneratorRecipe;
import net.minimaxi.environmentalgenerators.recipe.ModRecipes;
import net.minimaxi.environmentalgenerators.world.level.block.ModBlocks;

import java.util.List;
import java.util.Objects;

@JeiPlugin
public class ModJeiPlugin implements IModPlugin {
    private static RecipeType<RecipeHolder<GeneratorRecipe>> generating;

    public static RecipeType<RecipeHolder<GeneratorRecipe>> generating() {
        if (generating == null) {
            generating = RecipeType.createFromVanilla(ModRecipes.GENERATOR_TYPE.get());
        }
        return generating;
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new GeneratorRecipeCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager manager = Objects.requireNonNull(Minecraft.getInstance().level).getRecipeManager();
        List<RecipeHolder<GeneratorRecipe>> recipes = manager.getAllRecipesFor(ModRecipes.GENERATOR_TYPE.get());
        registration.addRecipes(generating(), recipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(generating(), ModBlocks.ENVIRONMENTAL_GENERATOR_T1.get());
        registration.addRecipeCatalysts(generating(), ModBlocks.ENVIRONMENTAL_GENERATOR_T2.get());
        registration.addRecipeCatalysts(generating(), ModBlocks.ENVIRONMENTAL_GENERATOR_T3.get());
        registration.addRecipeCatalysts(generating(), ModBlocks.ENVIRONMENTAL_GENERATOR_T4.get());
    }
}
