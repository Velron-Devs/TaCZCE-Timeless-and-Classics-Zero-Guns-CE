package velrondevs.tacz.guns.recycling;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import velrondevs.tacz.guns.api.item.IAmmo;
import velrondevs.tacz.guns.api.item.IGun;
import velrondevs.tacz.guns.api.item.attachment.AttachmentType;
import velrondevs.tacz.guns.init.ModIngredientTypes;

import java.util.stream.Stream;

/**
 * Matches a gun or ammo item by its id. A gun only matches while it holds nothing that recycling would
 * destroy: no rounds (magazine, barrel or dummy ammo) and no removable attachment.
 */
public record UnusedIngredient(Item item, ResourceLocation id) implements ICustomIngredient {
    public static final MapCodec<UnusedIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(UnusedIngredient::item),
            ResourceLocation.CODEC.fieldOf("id").forGetter(UnusedIngredient::id)
    ).apply(instance, UnusedIngredient::new));

    @Override
    public boolean test(ItemStack stack) {
        if (!stack.is(item)) {
            return false;
        }
        if (stack.getItem() instanceof IGun gun) {
            return gun.getGunId(stack).equals(id) && isStripped(gun, stack);
        }
        return stack.getItem() instanceof IAmmo ammo && ammo.getAmmoId(stack).equals(id);
    }

    private static boolean isStripped(IGun gun, ItemStack stack) {
        if (gun.getCurrentAmmoCount(stack) > 0 || gun.hasBulletInBarrel(stack) || gun.useDummyAmmo(stack)) {
            return false;
        }
        CompoundTag data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        for (AttachmentType type : AttachmentType.values()) {
            // same key as GunItemDataAccessor: "Attachment" + type, holding a saved ItemStack
            String key = "Attachment" + type.name();
            if (!data.contains(key, Tag.TAG_COMPOUND)) {
                continue;
            }
            CompoundTag attachment = data.getCompound(key);
            CompoundTag extra = attachment.getCompound("components").getCompound(DataComponents.CUSTOM_DATA.toString());
            // virtual OEM attachments are free parts of the gun, not items the player put in
            if (attachment.contains("id") && !extra.getBoolean("VirtualOemAttachment")) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Stream<ItemStack> getItems() {
        ItemStack stack = new ItemStack(item);
        if (item instanceof IGun gun) {
            gun.setGunId(stack, id);
        } else if (item instanceof IAmmo ammo) {
            ammo.setAmmoId(stack, id);
        }
        return Stream.of(stack);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return ModIngredientTypes.UNUSED_INGREDIENT_TYPE.get();
    }
}
