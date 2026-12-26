package velrondevs.tacz.guns.compat.rei;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

/**
 * One workbench recipe or one page of a query result.
 *
 * @param header   text above the input grid, if the layout has one
 * @param footer   text below the input grid (page number or "more")
 * @param recipeId gun smith table recipe to select on transfer, null for queries
 */
public record TaczReiDisplay(CategoryIdentifier<TaczReiDisplay> category,
                             List<EntryIngredient> inputs,
                             EntryIngredient output,
                             @Nullable Component header,
                             @Nullable Component footer,
                             @Nullable ResourceLocation recipeId) implements Display {
    @Override
    public List<EntryIngredient> getInputEntries() {
        return inputs;
    }

    @Override
    public List<EntryIngredient> getOutputEntries() {
        return List.of(output);
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return category;
    }

    @Override
    public Optional<ResourceLocation> getDisplayLocation() {
        return Optional.ofNullable(recipeId);
    }
}
