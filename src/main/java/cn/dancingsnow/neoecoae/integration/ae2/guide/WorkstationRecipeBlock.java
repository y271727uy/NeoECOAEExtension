package cn.dancingsnow.neoecoae.integration.ae2.guide;

import appeng.client.guidebook.document.LytRect;
import appeng.client.guidebook.document.block.AlignItems;
import appeng.client.guidebook.document.block.LytBlock;
import appeng.client.guidebook.document.block.LytHBox;
import appeng.client.guidebook.document.block.LytParagraph;
import appeng.client.guidebook.document.block.LytSlot;
import appeng.client.guidebook.document.block.LytVBox;
import appeng.client.guidebook.document.interaction.GuideTooltip;
import appeng.client.guidebook.document.interaction.InteractiveElement;
import appeng.client.guidebook.document.interaction.ItemTooltip;
import appeng.client.guidebook.document.interaction.TextTooltip;
import appeng.client.guidebook.layout.LayoutContext;
import appeng.client.guidebook.render.RenderContext;
import appeng.core.AppEng;
import cn.dancingsnow.neoecoae.all.NEBlocks;
import cn.dancingsnow.neoecoae.all.NERecipeTypes;
import cn.dancingsnow.neoecoae.grid.crafting.display.format.DisplayNumbers;
import cn.dancingsnow.neoecoae.gui.common.HostText;
import cn.dancingsnow.neoecoae.platform.recipe.SizedIngredient;
import cn.dancingsnow.neoecoae.recipe.IntegratedWorkingStationRecipe;
import cn.dancingsnow.neoecoae.recipe.LargeIntegratedWorkingStationRecipe;
import io.github.fabricators_of_create.porting_lib.fluids.FluidStack;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

/** Workstation recipes for the {@code <RecipeFor>} and {@code <Recipe>} tags of AE2's guidebook. */
public final class WorkstationRecipeBlock extends LytVBox {
    private static final String PREFIX = "gui.neoecoae.large_integrated_working_station.";
    private static final ResourceLocation ARROW_LIGHT = AppEng.makeId("ae2guide/gui/recipe_arrow_light.png");
    private static final ResourceLocation ARROW_DARK = AppEng.makeId("ae2guide/gui/recipe_arrow_dark.png");
    private static final int CYCLE_MILLIS = 2000;

    /** The first workstation recipe that makes the item, or null. */
    public static @Nullable LytBlock forResult(RecipeManager recipes, Item item) {
        for (var recipe : recipes.getAllRecipesFor(NERecipeTypes.INTEGRATED_WORKING_STATION.get())) {
            if (recipe.itemOutput().is(item)) return forRecipe(recipe);
        }
        for (var recipe : recipes.getAllRecipesFor(NERecipeTypes.LARGE_INTEGRATED_WORKING_STATION.get())) {
            if (recipe.display().itemOutput().is(item)) return forRecipe(recipe);
        }
        return null;
    }

    public static @Nullable LytBlock forRecipe(Recipe<?> recipe) {
        if (recipe instanceof IntegratedWorkingStationRecipe small) {
            return new WorkstationRecipeBlock(small, "category.neoecoae.integrated_working_station", 3);
        }
        if (recipe instanceof LargeIntegratedWorkingStationRecipe large) {
            return new WorkstationRecipeBlock(large.display(), "category.neoecoae.large_integrated_working_station", 4);
        }
        return null;
    }

    private WorkstationRecipeBlock(IntegratedWorkingStationRecipe recipe, String titleKey, int columns) {
        setPadding(5);
        setGap(3);

        var header = row();
        header.append(new Icon(new ItemStack(NEBlocks.INTEGRATED_WORKING_STATION)));
        var title = new LytParagraph();
        title.appendComponent(Component.translatable(titleKey));
        header.append(title);
        append(header);

        var body = row();
        if (!recipe.inputItems().isEmpty()) body.append(itemGrid(recipe.inputItems(), columns));
        FluidStack[] fluids = recipe.inputFluid().getFluids();
        if (fluids.length > 0 && !fluids[0].isEmpty()) body.append(new FluidSlot(fluids));
        body.append(new Arrow());
        if (recipe.hasItemOutput()) body.append(new ItemSlot(new ItemStack[] {recipe.itemOutput().copy()}));
        if (recipe.hasFluidOutput()) body.append(new FluidSlot(new FluidStack[] {recipe.fluidOutput().copy()}));
        append(body);

        var details = new LytParagraph();
        details.appendComponent(Component.translatable(PREFIX + "recipe_energy_value",
            Component.literal(DisplayNumbers.grouped(Integer.toString(recipe.energy())) + " AE")));
        details.appendBreak();
        details.appendComponent(Component.translatable(PREFIX + "time_label").append(": ")
            .append(Component.translatable(PREFIX + "recipe_duration", recipe.processingTicks(),
                BigDecimal.valueOf(recipe.processingTicks()).divide(BigDecimal.valueOf(20))
                    .stripTrailingZeros().toPlainString())));
        append(details);
    }

    @Override
    public void render(RenderContext context) {
        context.renderPanel(getBounds());
        super.render(context);
    }

    private static LytHBox row() {
        var row = new LytHBox();
        row.setGap(2);
        row.setAlignItems(AlignItems.CENTER);
        return row;
    }

    private static LytBlock itemGrid(List<SizedIngredient> ingredients, int columns) {
        var grid = new LytVBox();
        LytHBox row = null;
        for (int i = 0; i < ingredients.size(); i++) {
            if (i % columns == 0) {
                row = new LytHBox();
                grid.append(row);
            }
            row.append(new ItemSlot(ingredients.get(i).getItems()));
        }
        return grid;
    }

    private static int cycle(int length) {
        return (int) ((System.currentTimeMillis() / CYCLE_MILLIS) % length);
    }

    /** A block of fixed size that only draws itself. */
    private abstract static class Fixed extends LytBlock {
        private final int width;
        private final int height;

        private Fixed(int width, int height) {
            this.width = width;
            this.height = height;
        }

        @Override
        protected LytRect computeLayout(LayoutContext context, int x, int y, int availableWidth) {
            return new LytRect(x, y, width, height);
        }

        @Override protected void onLayoutMoved(int deltaX, int deltaY) {}
        @Override public void renderBatch(RenderContext context, MultiBufferSource buffers) {}
    }

    private static final class Icon extends Fixed {
        private final ItemStack stack;

        private Icon(ItemStack stack) {
            super(8, 8);
            this.stack = stack;
        }

        @Override
        public void render(RenderContext context) {
            context.renderItem(stack, bounds.x(), bounds.y(), 8, 8);
        }
    }

    private static final class Arrow extends Fixed {
        private Arrow() {
            super(24, 17);
        }

        @Override
        public void render(RenderContext context) {
            context.fillTexturedRect(bounds, context.isDarkMode() ? ARROW_DARK : ARROW_LIGHT);
        }
    }

    private abstract static class Slot extends Fixed implements InteractiveElement {
        private Slot() {
            super(LytSlot.OUTER_SIZE, LytSlot.OUTER_SIZE);
        }

        @Override
        public void render(RenderContext context) {
            context.fillTexturedRect(bounds, context.isDarkMode() ? LytSlot.SLOT_DARK : LytSlot.SLOT_LIGHT);
        }
    }

    /** Keeps stack counts, unlike AE2's ingredient slot. */
    private static final class ItemSlot extends Slot {
        private final ItemStack[] stacks;

        private ItemSlot(ItemStack[] stacks) {
            this.stacks = stacks;
        }

        private ItemStack displayed() {
            return stacks.length == 0 ? ItemStack.EMPTY : stacks[cycle(stacks.length)];
        }

        @Override
        public void render(RenderContext context) {
            super.render(context);
            ItemStack stack = displayed();
            if (!stack.isEmpty()) context.renderItem(stack, bounds.x() + 1, bounds.y() + 1, 1, 16, 16);
        }

        @Override
        public Optional<GuideTooltip> getTooltip(float x, float y) {
            ItemStack stack = displayed();
            return stack.isEmpty() ? Optional.empty() : Optional.of(new ItemTooltip(stack));
        }
    }

    /** Shows the fluid texture, with name and exact amount in its tooltip. */
    private static final class FluidSlot extends Slot {
        private final FluidStack[] stacks;

        private FluidSlot(FluidStack[] stacks) {
            this.stacks = stacks;
        }

        @Override
        public void render(RenderContext context) {
            super.render(context);
            FluidStack stack = stacks[cycle(stacks.length)];
            context.renderFluid(stack.getFluid(), stack.getTag(), bounds.x() + 1, bounds.y() + 1, 1, 16, 16);
        }

        @Override
        public Optional<GuideTooltip> getTooltip(float x, float y) {
            FluidStack stack = stacks[cycle(stacks.length)];
            return Optional.of(new TextTooltip(stack.getDisplayName(),
                Component.literal(HostText.fluid(stack.getAmount())).withStyle(ChatFormatting.GRAY)));
        }
    }
}
