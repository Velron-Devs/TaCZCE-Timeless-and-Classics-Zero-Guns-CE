package velrondevs.tacz.guns.compat.wthit;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaConfig;
import mcp.mobius.waila.api.WailaConstants;
import velrondevs.tacz.guns.compat.network.NetworkTableBlock;

/** Workbenches are named after their content pack entry; the network ones keep their block name. */
enum WthitTableName implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendHead(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlock() instanceof NetworkTableBlock) && !accessor.getStack().isEmpty()) {
            tooltip.setLine(WailaConstants.OBJECT_NAME_TAG, IWailaConfig.get().getFormatter()
                    .blockName(accessor.getStack().getHoverName().getString()));
        }
    }
}
