package velrondevs.tacz.guns.compat.rei;

import velrondevs.tacz.guns.inventory.GunSmithTableMenu;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandler;
import net.minecraft.network.chat.Component;

public class GunSmithTableReiTransferHandler implements TransferHandler {
    @Override
    public Result handle(Context context) {
        if (!(context.getMenu() instanceof GunSmithTableMenu menu)
                || !(context.getDisplay() instanceof TaczReiDisplay display)
                || display.recipeId() == null
                || context.getMinecraft().level == null) {
            return Result.createNotApplicable();
        }
        if (!menu.canSelectRecipe(display.recipeId(), context.getMinecraft().level.getRecipeManager())) {
            return Result.createFailed(Component.translatable("jei.tacz.gun_smith_table.recipe_unavailable"))
                    .blocksFurtherHandling(false);
        }
        if (context.isActuallyCrafting()) {
            // The table crafts from the player's inventory; transferring only selects the recipe.
            menu.requestRecipeSelection(display.recipeId());
        }
        // true: go back to the workbench screen, which consumes the selection request.
        return Result.createSuccessful().blocksFurtherHandling(true);
    }
}
