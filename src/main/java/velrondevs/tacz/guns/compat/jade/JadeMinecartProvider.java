package velrondevs.tacz.guns.compat.jade;

import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import velrondevs.tacz.guns.compat.tooltip.BlockOverlays;
import velrondevs.tacz.guns.compat.tooltip.OverlayIds;

enum JadeMinecartProvider implements IEntityComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        BlockOverlays.targetMinecart(new JadeLines(tooltip), accessor.getEntity(), accessor.getPlayer());
    }

    @Override
    public ResourceLocation getUid() {
        return OverlayIds.TARGET_MINECART;
    }
}
