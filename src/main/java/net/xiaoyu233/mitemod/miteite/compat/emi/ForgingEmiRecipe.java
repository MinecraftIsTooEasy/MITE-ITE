package net.xiaoyu233.mitemod.miteite.compat.emi;

import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.TextWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.runtime.EmiDrawContext;
import net.minecraft.Item;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;
import net.minecraft.ItemTool;
import net.minecraft.Material;
import net.minecraft.ResourceLocation;
import net.xiaoyu233.mitemod.miteite.api.forging.ForgingSlot;
import net.xiaoyu233.mitemod.miteite.api.forging.ForgingSlotDefinition;
import net.xiaoyu233.mitemod.miteite.api.forging.IForgingRecipe;
import net.xiaoyu233.mitemod.miteite.item.recipe.IFaultFeedback;
import net.xiaoyu233.mitemod.miteite.registry.ITERegistryImpl;
import org.jetbrains.annotations.Nullable;
import shims.java.net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class ForgingEmiRecipe implements EmiRecipe {
    private static final ResourceLocation BACKGROUND = new ResourceLocation("emi", "textures/gui/background.png");

    private final EmiRecipeCategory category;
    private final IForgingRecipe recipe;
    private final EmiIngredient toolInput;
    private final EmiIngredient toolOutput;
    private final List<EmiStack> outputStacks;
    private final List<EmiStack> materialInputs;
    private final List<IFaultFeedback> faultFeedbacks;
    private final ResourceLocation id;
    private final int materialSlotCount;
    private final EmiIngredient axeInput;
    private final EmiIngredient hammerInput;

    public ForgingEmiRecipe(EmiRecipeCategory category, IForgingRecipe recipe) {
        this.category = category;
        this.recipe = recipe;

        List<Item> tools;
        if (recipe.getTool() != null) {
            tools = Collections.singletonList(recipe.getTool());
        } else if (recipe.getMaterial() != null) {
            Material material = recipe.getMaterial();
            tools = Arrays.stream(Item.itemsList)
                    .filter(Objects::nonNull)
                    .filter(item -> item instanceof ItemTool || item instanceof ItemArmor)
                    .filter(item -> item.getMaterialForRepairs() == material)
                    .toList();
        } else {
            tools = Collections.emptyList();
        }
        List<EmiStack> inputs = tools.stream()
                .map(item -> EmiStack.of(stackOf(item, recipe.getLevelToUpgrade())))
                .toList();
        List<EmiStack> outputs = tools.stream()
                .map(item -> EmiStack.of(stackOf(item, recipe.getLevelToUpgrade() + 1)))
                .toList();
        this.toolInput = inputs.isEmpty() ? EmiStack.EMPTY : EmiIngredient.of(inputs);
        this.toolOutput = outputs.isEmpty() ? EmiStack.EMPTY : EmiIngredient.of(outputs);
        this.outputStacks = outputs;

        this.materialInputs = recipe.getMaterials().stream()
                .map(stack -> EmiStack.of(stack, stack.stackSize))
                .toList();
        this.faultFeedbacks = recipe.getFailureEffects().stream()
                .filter(Objects::nonNull)
                .filter(feedback -> feedback instanceof IFaultFeedback)
                .map(feedback -> (IFaultFeedback) feedback)
                .toList();

        int materialSlots = 0;
        ForgingSlotDefinition axeSlot = null;
        ForgingSlotDefinition hammerSlot = null;
        for (ForgingSlotDefinition definition : ITERegistryImpl.forgingSlots) {
            if (definition.getType() == ForgingSlot.MATERIAL) {
                materialSlots++;
            } else if (definition.getType() == ForgingSlot.AXE) {
                axeSlot = definition;
            } else if (definition.getType() == ForgingSlot.HAMMER) {
                hammerSlot = definition;
            }
        }
        this.materialSlotCount = Math.max(materialSlots, recipe.getMaterials().size());
        this.axeInput = axeSlot == null ? null : (recipe.requiresAxe() ? ingredientOfValid(axeSlot) : EmiStack.EMPTY);
        this.hammerInput = hammerSlot == null ? null : (recipe.requiresHammer() ? ingredientOfValid(hammerSlot) : EmiStack.EMPTY);

        this.id = new ResourceLocation("miteite", "forging/" + recipeKey(recipe));
    }

    private static EmiIngredient ingredientOfValid(ForgingSlotDefinition definition) {
        List<EmiStack> stacks = new ArrayList<>();
        for (Item item : Item.itemsList) {
            if (item == null) {
                continue;
            }
            ItemStack stack = new ItemStack(item, 1);
            if (definition.isItemValid(stack)) {
                stacks.add(EmiStack.of(stack));
            }
        }
        return stacks.isEmpty() ? EmiStack.EMPTY : EmiIngredient.of(stacks);
    }

    public static String recipeKey(IForgingRecipe recipe) {
        return sanitize(recipe) + "/" + recipe.getLevelToUpgrade();
    }

    private static ItemStack stackOf(Item item, int grade) {
        ItemStack stack = new ItemStack(item, 1);
        stack.setForgingGrade(grade);
        return stack;
    }

    private static String sanitize(IForgingRecipe recipe) {
        if (recipe.getTool() != null) {
            return "item_" + recipe.getTool().itemID;
        }
        Material material = recipe.getMaterial();
        if (material == null) {
            return "unknown";
        }
        return Optional.ofNullable(material.getName())
                .map(name -> name.toLowerCase().replaceAll("[^a-z0-9/._-]", "_"))
                .orElse("unknown");
    }

    private int infoRows() {
        return 5 + this.faultFeedbacks.size();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return this.category;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return this.id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return Stream.concat(Stream.of(this.toolInput), this.materialInputs.stream()).toList();
    }

    @Override
    public List<EmiStack> getOutputs() {
        return this.outputStacks;
    }

    @Override
    public int getDisplayWidth() {
        return Math.max(150, this.materialSlotCount * 18 + 60);
    }

    @Override
    public int getDisplayHeight() {
        return 52 + infoRows() * 10 + 8;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addDrawable(0, 0, this.getDisplayWidth(), getDisplayHeight(), (draw, mouseX, mouseY, delta) ->
                EmiRenderHelper.drawNinePatch(EmiDrawContext.wrap(draw), BACKGROUND, 0, 0, this.getDisplayWidth(), 52, 27, 0, 4, 1));
        int slot = 18;
        int arrow = 24;
        int width = this.getDisplayWidth();
        int x1 = (width - (slot * 2 + arrow + 8)) / 2;
        widgets.addSlot(this.toolInput, x1, 6).recipeContext(this);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, x1 + slot + 4, 6);
        widgets.addSlot(this.toolOutput, x1 + slot + 4 + arrow + 4, 6).recipeContext(this);

        int x2 = (width - this.materialSlotCount * slot) / 2;
        for (int i = 0; i < this.materialSlotCount; i++) {
            int ingX = x2 + i * slot;
            if (i < this.materialInputs.size()) {
                widgets.addSlot(this.materialInputs.get(i), ingX, 28);
            } else {
                widgets.addSlot(ingX, 28);
            }
        }

        widgets.addText(Text.literal(this.recipe.getLevelToUpgrade() + " -> " + (this.recipe.getLevelToUpgrade() + 1)), 4, 6, 0xFFFFFF, true);

        if (this.hammerInput != null) {
            widgets.addSlot(this.hammerInput, width - 4 - slot, 6);
        }
        if (this.axeInput != null) {
            widgets.addSlot(this.axeInput, width - 4 - slot, 28);
        }

        int y = 56;
        widgets.addText(Text.translatable("gui.forgingTable.chanceOfFailure"), 4, y, 0xFFFFFF, true);
        widgets.addText(Text.literal(this.recipe.getFailureChance() + "%"), width - 4, y, 0xFFFFFF, true).horizontalAlign(TextWidget.Alignment.END);

        widgets.addText(Text.translatable("gui.forgingTable.time"), 4, y + 10, 0xFFFFFF, true);
        widgets.addText(Text.literal(this.recipe.getTimeRequirement() / 20.0F + "S"), width - 4, y + 10, 0xFFFFFF, true).horizontalAlign(TextWidget.Alignment.END);

        widgets.addText(Text.translatable("gui.forgingTable.axeCost"), 4, y + 20, 0xFFFFFF, true);
        widgets.addText(Text.literal(String.valueOf(this.recipe.getAxeDurabilityCost())), width - 4, y + 20, 0xFFFFFF, true).horizontalAlign(TextWidget.Alignment.END);

        widgets.addText(Text.translatable("gui.forgingTable.hammerCost"), 4, y + 30, 0xFFFFFF, true);
        widgets.addText(Text.literal(String.valueOf(this.recipe.getHammerDurabilityCost())), width - 4, y + 30, 0xFFFFFF, true).horizontalAlign(TextWidget.Alignment.END);

        widgets.addText(Text.translatable("gui.forgingTable.ifFail"), 4, y + 40, 0xFFFF55, true);

        for (IFaultFeedback feedback : this.faultFeedbacks) {
            widgets.addText(Text.literal("   ").append(Text.translatable(feedback.getName(), feedback.getData())), 4, y + 50 + 10 * faultFeedbacks.indexOf(feedback), 0xFF5555, true);
        }
    }
}
