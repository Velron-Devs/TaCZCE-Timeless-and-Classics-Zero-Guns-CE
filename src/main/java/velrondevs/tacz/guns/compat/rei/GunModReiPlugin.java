package velrondevs.tacz.guns.compat.rei;

import velrondevs.tacz.guns.GunMod;
import velrondevs.tacz.guns.api.TimelessAPI;
import velrondevs.tacz.guns.api.item.builder.BlockItemBuilder;
import velrondevs.tacz.guns.compat.jei.entry.AmmoQueryEntry;
import velrondevs.tacz.guns.compat.jei.entry.AttachmentQueryData;
import velrondevs.tacz.guns.compat.jei.entry.AttachmentQueryEntry;
import velrondevs.tacz.guns.compat.jei.entry.GunAmmoQueryEntry;
import velrondevs.tacz.guns.compat.jei.entry.GunAttachmentQueryEntry;
import velrondevs.tacz.guns.config.GunToggleConfig;
import velrondevs.tacz.guns.crafting.AmmoStorageUpgradeRecipe;
import velrondevs.tacz.guns.crafting.GunSmithTableRecipe;
import velrondevs.tacz.guns.init.ModCreativeTabs;
import velrondevs.tacz.guns.init.ModRecipe;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.EntryRegistry;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandlerRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCustomShapedDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@REIPluginClient
public class GunModReiPlugin implements REIClientPlugin {
    private static final CategoryIdentifier<TaczReiDisplay> ATTACHMENT_QUERY = category("attachment_query");
    private static final CategoryIdentifier<TaczReiDisplay> GUN_ATTACHMENT_QUERY = category("gun_attachment_query");
    private static final CategoryIdentifier<TaczReiDisplay> GUN_AMMO_QUERY = category("gun_ammo_query");
    private static final CategoryIdentifier<TaczReiDisplay> AMMO_QUERY = category("ammo_query");

    @Override
    public void registerCategories(CategoryRegistry registry) {
        for (var entry : TimelessAPI.getAllCommonBlockIndex()) {
            var block = entry.getValue().getBlock();
            ItemStack icon = BlockItemBuilder.create(block).setId(entry.getKey()).build();
            CategoryIdentifier<TaczReiDisplay> id = workbench(entry.getKey());
            registry.add(new TaczReiCategory(id, TaczReiCategory.Layout.GUN_SMITH_TABLE, icon, block.getName(icon)));
            registry.addWorkstations(id, EntryStacks.of(icon));
        }
        registry.add(new TaczReiCategory(ATTACHMENT_QUERY, TaczReiCategory.Layout.ATTACHMENT_QUERY,
                ModCreativeTabs.ATTACHMENT_SCOPE_TAB.get().getIconItem(),
                Component.translatable("jei.tacz.attachment_query.title")));
        registry.add(new TaczReiCategory(GUN_ATTACHMENT_QUERY, TaczReiCategory.Layout.GUN_ATTACHMENT_QUERY,
                ModCreativeTabs.GUN_RIFLE_TAB.get().getIconItem(),
                Component.translatable("jei.tacz.gun_attachment_query.title")));
        registry.add(new TaczReiCategory(GUN_AMMO_QUERY, TaczReiCategory.Layout.GUN_AMMO_QUERY,
                ModCreativeTabs.GUN_RIFLE_TAB.get().getIconItem(),
                Component.translatable("jei.tacz.gun_ammo_query.title")));
        registry.add(new TaczReiCategory(AMMO_QUERY, TaczReiCategory.Layout.AMMO_QUERY,
                ModCreativeTabs.AMMO_TAB.get().getIconItem(),
                Component.translatable("jei.tacz.ammo_query.title")));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        if (Minecraft.getInstance().level == null) {
            return;
        }
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();
        registerWorkbenchRecipes(registry, recipeManager);
        registerAmmoStorageRecipes(registry, recipeManager);

        AttachmentQueryData attachmentQueries = AttachmentQueryData.load();
        attachmentQueries.attachmentQueries().forEach(entry -> registry.add(attachmentQuery(entry)));
        attachmentQueries.gunAttachmentQueries().forEach(entry -> registry.add(gunAttachmentQuery(entry)));

        List<GunAmmoQueryEntry> gunAmmoEntries = GunAmmoQueryEntry.getAllGunAmmoQueryEntries();
        gunAmmoEntries.forEach(entry -> registry.add(new TaczReiDisplay(GUN_AMMO_QUERY,
                List.of(EntryIngredients.of(entry.getAmmoStack())), EntryIngredients.of(entry.getGunStack()),
                Component.translatable("jei.tacz.gun_ammo_query.ammo"), null, null)));
        AmmoQueryEntry.getAllAmmoQueryEntries(gunAmmoEntries).forEach(entry -> registry.add(new TaczReiDisplay(AMMO_QUERY,
                ingredients(entry.getGunStacks()), EntryIngredients.of(entry.getAmmoStack()),
                Component.translatable("jei.tacz.ammo_query.guns", entry.getTotalGunCount()),
                pageText("jei.tacz.ammo_query.page", entry.getPageNumber(), entry.getPageCount()), null)));
    }

    @Override
    public void registerTransferHandlers(TransferHandlerRegistry registry) {
        registry.register(new GunSmithTableReiTransferHandler());
    }

    @Override
    public void registerEntries(EntryRegistry registry) {
        registry.removeEntryIf(entry -> entry.getValue() instanceof ItemStack stack && GunToggleConfig.isDisabled(stack));
    }

    private void registerWorkbenchRecipes(DisplayRegistry registry, RecipeManager recipeManager) {
        List<RecipeHolder<GunSmithTableRecipe>> recipes = recipeManager.getAllRecipesFor(ModRecipe.GUN_SMITH_TABLE_CRAFTING.get());
        for (var block : TimelessAPI.getAllCommonBlockIndex()) {
            CategoryIdentifier<TaczReiDisplay> id = workbench(block.getKey());
            var blockIndex = block.getValue();
            blockIndex.getFilter().filter(recipes, RecipeHolder::id).stream()
                    .filter(recipe -> blockIndex.getData().getTabs().stream()
                            .anyMatch(tab -> Objects.equals(tab.id(), recipe.value().getResult().getGroup())))
                    .filter(recipe -> !GunToggleConfig.isDisabled(recipe.value().getOutput()))
                    .forEach(holder -> {
                        List<EntryIngredient> inputs = holder.value().getInputs().stream()
                                .map(input -> EntryIngredients.ofItemStacks(Arrays.stream(input.getIngredient().getItems())
                                        .map(stack -> stack.copyWithCount(input.getCount()))
                                        .toList()))
                                .toList();
                        registry.add(new TaczReiDisplay(id, inputs, EntryIngredients.of(holder.value().getOutput()),
                                null, null, holder.id()));
                    });
        }
    }

    /** REI skips special recipes, so the ammo storage upgrades are added as shaped displays. */
    private void registerAmmoStorageRecipes(DisplayRegistry registry, RecipeManager recipeManager) {
        RegistryAccess registryAccess = Minecraft.getInstance().level.registryAccess();
        for (RecipeHolder<CraftingRecipe> holder : recipeManager.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (holder.value() instanceof AmmoStorageUpgradeRecipe recipe) {
                registry.add(new DefaultCustomShapedDisplay(holder,
                        EntryIngredients.ofIngredients(recipe.getIngredients()),
                        List.of(EntryIngredients.of(recipe.getResultItem(registryAccess))),
                        recipe.getRecipeWidth(), recipe.getRecipeHeight()));
            }
        }
    }

    private static TaczReiDisplay attachmentQuery(AttachmentQueryEntry entry) {
        List<EntryIngredient> inputs = new ArrayList<>(ingredients(entry.getAllowGunStacks()));
        Component more = null;
        if (!entry.getExtraAllowGunStacks().isEmpty()) {
            // The last slot cycles through the guns that do not fit.
            inputs.add(EntryIngredients.ofItemStacks(entry.getExtraAllowGunStacks()));
            more = Component.translatable("jei.tacz.attachment_query.more");
        }
        return new TaczReiDisplay(ATTACHMENT_QUERY, inputs, EntryIngredients.of(entry.getAttachmentStack()),
                null, more, null);
    }

    private static TaczReiDisplay gunAttachmentQuery(GunAttachmentQueryEntry entry) {
        Component typeName = Component.translatable("tacz.type."
                + entry.getAttachmentType().name().toLowerCase(Locale.ROOT) + ".name");
        return new TaczReiDisplay(GUN_ATTACHMENT_QUERY,
                ingredients(entry.getAttachmentStacks()), EntryIngredients.of(entry.getGunStack()),
                Component.translatable("jei.tacz.gun_attachment_query.group", typeName, entry.getTotalAttachmentCount()),
                pageText("jei.tacz.gun_attachment_query.page", entry.getPageNumber(), entry.getPageCount()), null);
    }

    /** One ingredient per stack. */
    private static List<EntryIngredient> ingredients(List<ItemStack> stacks) {
        return stacks.stream().map(EntryIngredients::of).toList();
    }

    private static Component pageText(String key, int page, int pageCount) {
        return pageCount > 1 ? Component.translatable(key, page, pageCount) : null;
    }

    private static CategoryIdentifier<TaczReiDisplay> workbench(ResourceLocation blockId) {
        return category("gun_smith_table/" + blockId.toString().replace(':', '_'));
    }

    private static CategoryIdentifier<TaczReiDisplay> category(String path) {
        return CategoryIdentifier.of(GunMod.MOD_ID, path);
    }
}
