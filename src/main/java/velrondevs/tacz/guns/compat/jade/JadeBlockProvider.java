package velrondevs.tacz.guns.compat.jade;

import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import velrondevs.tacz.guns.compat.tooltip.BlockOverlays;
import velrondevs.tacz.guns.compat.tooltip.OverlayIds;
import velrondevs.tacz.guns.compat.tooltip.OverlayLines;
import velrondevs.tacz.guns.compat.tooltip.OverlayTarget;

import java.util.function.BiConsumer;

enum JadeBlockProvider implements IBlockComponentProvider {
    GUN_SMITH_TABLE(OverlayIds.GUN_SMITH_TABLE, BlockOverlays::gunSmithTable),
    NETWORK_STATUS(OverlayIds.NETWORK_STATUS, BlockOverlays::networkStatus),
    AMMO_STORAGE(OverlayIds.AMMO_STORAGE, BlockOverlays::ammoStorage),
    GUN_PEGBOARD(OverlayIds.GUN_PEGBOARD, BlockOverlays::gunPegboard),
    GUN_DISPLAY_CASE(OverlayIds.GUN_DISPLAY_CASE, BlockOverlays::gunDisplayCase),
    STATUE(OverlayIds.STATUE, BlockOverlays::statue),
    TARGET(OverlayIds.TARGET, BlockOverlays::target);

    private final ResourceLocation uid;
    private final BiConsumer<OverlayLines, OverlayTarget> content;

    JadeBlockProvider(ResourceLocation uid, BiConsumer<OverlayLines, OverlayTarget> content) {
        this.uid = uid;
        this.content = content;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        content.accept(new JadeLines(tooltip), new OverlayTarget(accessor.getLevel(), accessor.getPlayer(),
                accessor.getPosition(), accessor.getBlockState(), accessor.getHitResult().getLocation(),
                accessor.showDetails(), accessor.getServerData()));
    }

    @Override
    public ResourceLocation getUid() {
        return uid;
    }
}
