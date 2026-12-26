package velrondevs.tacz.guns.compat.tooltip;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The block being looked at.
 *
 * @param details whether the player asks for the long version
 * @param data    what the server sent, empty when it sent nothing
 */
public record OverlayTarget(Level level, Player player, BlockPos pos, BlockState state, Vec3 hit,
                            boolean details, CompoundTag data) {
}
