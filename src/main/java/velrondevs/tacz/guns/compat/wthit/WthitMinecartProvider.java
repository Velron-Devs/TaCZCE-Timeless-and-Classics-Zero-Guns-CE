package velrondevs.tacz.guns.compat.wthit;

import mcp.mobius.waila.api.IEntityAccessor;
import mcp.mobius.waila.api.IEntityComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import velrondevs.tacz.guns.compat.tooltip.BlockOverlays;
import velrondevs.tacz.guns.compat.tooltip.OverlayIds;

enum WthitMinecartProvider implements IEntityComponentProvider {
    INSTANCE;

    @Override
    public void appendBody(ITooltip tooltip, IEntityAccessor accessor, IPluginConfig config) {
        if (config.getBoolean(OverlayIds.TARGET_MINECART)) {
            BlockOverlays.targetMinecart(new WthitLines(tooltip), accessor.getEntity(), accessor.getPlayer());
        }
    }
}
