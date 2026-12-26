package velrondevs.tacz.guns.compat.wthit;

import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import net.minecraft.resources.ResourceLocation;
import velrondevs.tacz.guns.compat.tooltip.BlockOverlays;
import velrondevs.tacz.guns.compat.tooltip.OverlayIds;
import velrondevs.tacz.guns.compat.tooltip.OverlayLines;
import velrondevs.tacz.guns.compat.tooltip.OverlayTarget;

import java.util.function.BiConsumer;

enum WthitBlockProvider implements IBlockComponentProvider {
    GUN_SMITH_TABLE(OverlayIds.GUN_SMITH_TABLE, BlockOverlays::gunSmithTable),
    NETWORK_STATUS(OverlayIds.NETWORK_STATUS, BlockOverlays::networkStatus),
    AMMO_STORAGE(OverlayIds.AMMO_STORAGE, BlockOverlays::ammoStorage),
    GUN_PEGBOARD(OverlayIds.GUN_PEGBOARD, BlockOverlays::gunPegboard),
    GUN_DISPLAY_CASE(OverlayIds.GUN_DISPLAY_CASE, BlockOverlays::gunDisplayCase),
    STATUE(OverlayIds.STATUE, BlockOverlays::statue),
    TARGET(OverlayIds.TARGET, BlockOverlays::target);

    private final ResourceLocation id;
    private final BiConsumer<OverlayLines, OverlayTarget> content;

    WthitBlockProvider(ResourceLocation id, BiConsumer<OverlayLines, OverlayTarget> content) {
        this.id = id;
        this.content = content;
    }

    @Override
    public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
        if (config.getBoolean(id)) {
            content.accept(new WthitLines(tooltip), new OverlayTarget(accessor.getLevel(), accessor.getPlayer(),
                    accessor.getPosition(), accessor.getBlockState(), accessor.getBlockHitResult().getLocation(),
                    accessor.getPlayer().isShiftKeyDown(), accessor.getData().raw()));
        }
    }
}
