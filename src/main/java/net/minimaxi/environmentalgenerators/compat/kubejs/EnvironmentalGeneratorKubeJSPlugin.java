package net.minimaxi.environmentalgenerators.compat.kubejs;

import dev.latvian.mods.kubejs.plugin.ClassFilter;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;

public class EnvironmentalGeneratorKubeJSPlugin implements KubeJSPlugin {

    @Override
    public void registerClasses(ClassFilter filter) {
        filter.allow("net.minimaxi.environmentalgenerators.compat.kubejs");
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry event) {
        event.register(ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "generator"), EnvironmentalGeneratorRecipeSchema.SCHEMA);
    }
}
