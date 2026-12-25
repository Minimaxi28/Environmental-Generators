package net.minimaxi.environmentalgenerators.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minimaxi.environmentalgenerators.EnvironmentalGenerators;
import net.minimaxi.environmentalgenerators.recipe.GeneratorRecipe;
import net.minimaxi.environmentalgenerators.world.level.block.ModBlocks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GeneratorRecipeCategory implements IRecipeCategory<RecipeHolder<GeneratorRecipe>> {
    private final IDrawable icon;
    private final IDrawable background;
    private final int backgroundWidth = 160;
    private final int backgroundHeight = 60;

    public GeneratorRecipeCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(backgroundWidth, backgroundHeight);
        this.icon = helper.createDrawableItemStack(new ItemStack(ModBlocks.ENVIRONMENTAL_GENERATOR_T1.get()));
    }

    @Override
    public int getWidth() {
        return backgroundWidth;
    }

    @Override
    public int getHeight() {
        return backgroundHeight;
    }

    @Override
    public RecipeType<RecipeHolder<GeneratorRecipe>> getRecipeType() {
        return ModJeiPlugin.generating();
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.environmentalgenerators.title");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    private final int recipeInputX = 1;
    private final int recipeInputY = 1;
    private final int chanceToDecayTextX = 1;
    private final int chanceToDecayTextY = recipeInputY + 19;
    private final int willDecayIntoTextX = 1;
    private final int willDecayIntoTextY = chanceToDecayTextY + 11; // under recipe input slot
    private final int recipeOutputX = 1;
    private final int recipeOutputY = willDecayIntoTextY + 12; // under "decays into" text

    private final int lightningSpriteX = backgroundWidth - 17;
    private final int lightningSpriteY = 1;

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<GeneratorRecipe> recipeHolder, IFocusGroup focuses) {
        GeneratorRecipe recipe = recipeHolder.value();

        IRecipeSlotBuilder input = builder.addSlot(RecipeIngredientRole.INPUT, recipeInputX, recipeInputY);
        for (Block block : resolveBlocks(recipe)) {
            addBlock(input, block);
        }

        int x = recipeOutputX;

        // recipe.decayChance() == 0 is handled in draw() to add the info.png image
        if (recipe.decayChance() != 0 && recipe.becomes().isEmpty()) {
            IRecipeSlotBuilder output = builder.addSlot(RecipeIngredientRole.OUTPUT, x, recipeOutputY);
            addBlock(output, Blocks.BARRIER);
            output.addRichTooltipCallback((slotView, tooltip) ->
                    tooltip.add(Component.translatable("jei.environmentalgenerators.block_will_decay_into_air")));
        } else {
            double totalWeight = 0.0;
            for (GeneratorRecipe.Conversion conversion : recipe.becomes()) {
                totalWeight += conversion.weight();
            }

            for (GeneratorRecipe.Conversion conversion : recipe.becomes()) {
                IRecipeSlotBuilder output = builder.addSlot(RecipeIngredientRole.OUTPUT, x, recipeOutputY);
                addBlock(output, conversion.block());

                float weight = conversion.weight();
                float chance = totalWeight > 0.0 ? (float) (weight * 100.0 / totalWeight) : 0.0F;

                output.addRichTooltipCallback((slotView, tooltip) -> {
                    tooltip.add(Component.translatable("jei.environmentalgenerators.chance", formatChance(chance)));
                    tooltip.add(Component.translatable("jei.environmentalgenerators.weight", formatChance(weight)));
                });

                x += 18;
            }
        }
    }

    private static List<Block> resolveBlocks(GeneratorRecipe recipe) {
        return recipe.blocksOrTag().map(
                blocks -> blocks,
                tag -> {
                    List<Block> result = new ArrayList<>();
                    for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
                        result.add(holder.value());
                    }
                    return result;
                }
        );
    }

    private static void addBlock(IRecipeSlotBuilder slot, Block block) {
        Item item = block.asItem();
        if (item != Items.AIR) {
            slot.addItemStack(new ItemStack(item));
        } else {
            Fluid fluid = block.defaultBlockState().getFluidState().getType();
            if (fluid != Fluids.EMPTY) {
                slot.addFluidStack(fluid, 1000);
            }
        }
    }

    private static String formatChance(float chance) {
        // 50.0 -> 50, 33.33333 -> 33.33, 33,33333 -> 33,33
        String s = String.format("%.2f", chance);
        return s.replaceAll("[.,]?0+$", "");
    }

    private static final ResourceLocation INFO_SPRITE =
            ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "jei/info");

    private static final ResourceLocation LIGHTNING_SPRITE =
            ResourceLocation.fromNamespaceAndPath(EnvironmentalGenerators.MODID, "jei/lightning");

    @Override
    public void draw(RecipeHolder<GeneratorRecipe> recipeHolder, IRecipeSlotsView slots,
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics);

        // if block never decays, add the information I sprite in place of the output
        if (recipeHolder.value().decayChance() == 0) {
            guiGraphics.blitSprite(INFO_SPRITE, recipeOutputX, recipeOutputY, 16, 16);
        }

        // add the lightning strike sprite top left
        guiGraphics.blitSprite(LIGHTNING_SPRITE, lightningSpriteX, lightningSpriteY, 16, 16);

        Font font = Minecraft.getInstance().font;

        // "Chance to decay" text
        guiGraphics.drawString(font, Component.translatable("jei.environmentalgenerators.chance_to_decay", formatChance(recipeHolder.value().decayChance())), chanceToDecayTextX, chanceToDecayTextY, 0xFFFFFF);

        // make the "XX FE" text always on the left of the lightning strike sprite, close to it
        Component energyPerTickText = Component.literal(recipeHolder.value().energy() + " FE");
        int energyPerTickX = backgroundWidth - 17 - font.width(energyPerTickText) - 2;
        guiGraphics.drawString(font, energyPerTickText, energyPerTickX, 5, 0xFFFFFFFF);

        // "Decays into:" text
        guiGraphics.drawString(font, Component.translatable("jei.environmentalgenerators.decays_into"), willDecayIntoTextX, willDecayIntoTextY, 0xFFFFFFFF);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<GeneratorRecipe> recipeHolder,
                           IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (recipeHolder.value().decayChance() == 0
                && mouseX >= recipeOutputX && mouseX < recipeOutputX + 16
                && mouseY >= recipeOutputY && mouseY < recipeOutputY + 16) {
            tooltip.add(Component.translatable("jei.environmentalgenerators.block_never_decays"));
        }

        if (mouseX >= lightningSpriteX && mouseX < lightningSpriteX + 16
                && mouseY >= lightningSpriteY && mouseY < lightningSpriteY + 16) {
            tooltip.add(Component.translatable("jei.environmentalgenerators.fe_per_generation_tick.tooltip"));
        }
    }
}
