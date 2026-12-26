package velrondevs.tacz.guns.compat.network;

import velrondevs.tacz.guns.inventory.GunSmithTableMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

/** Network state of an open table menu. The server keeps the table, the client keeps the counts. */
public final class NetworkTableSession {
    private static final int REFRESH_TICKS = 20;

    @Nullable
    private final NetworkTableBlockEntity host;

    private ResourceLocation requestedRecipe;
    private ResourceLocation countedRecipe;
    private int[] counts = new int[0];
    private boolean offline;
    private int ticksSinceRequest;
    private long lastQueryTick = Long.MIN_VALUE;

    private NetworkTableSession(@Nullable NetworkTableBlockEntity host) {
        this.host = host;
    }

    public static NetworkTableSession server(NetworkTableBlockEntity host) {
        return new NetworkTableSession(host);
    }

    public static NetworkTableSession client() {
        return new NetworkTableSession(null);
    }

    public boolean isUsableBy(Player player) {
        return host == null || player instanceof ServerPlayer serverPlayer && host.isUsableBy(serverPlayer);
    }

    @Nullable
    public MaterialNetwork open(Player player) {
        return host != null && player instanceof ServerPlayer serverPlayer ? host.openNetwork(serverPlayer) : null;
    }

    /** Server side flood protection: at most one count query per tick. */
    public boolean acceptQuery(long gameTime) {
        if (gameTime == lastQueryTick) {
            return false;
        }
        lastQueryTick = gameTime;
        return true;
    }

    /** Client side, once per tick: true when the counts have to be asked for again. */
    public boolean shouldRequest(ResourceLocation recipeId) {
        if (!recipeId.equals(requestedRecipe) || ++ticksSinceRequest >= REFRESH_TICKS) {
            requestedRecipe = recipeId;
            ticksSinceRequest = 0;
            return true;
        }
        return false;
    }

    public void invalidate() {
        requestedRecipe = null;
    }

    public void receive(ResourceLocation recipeId, int[] networkCounts, boolean online) {
        this.countedRecipe = recipeId;
        this.counts = networkCounts;
        this.offline = !online;
    }

    public boolean isOffline() {
        return offline;
    }

    public static int countFor(GunSmithTableMenu menu, ResourceLocation recipeId, int ingredient) {
        NetworkTableSession session = menu.getNetworkSession();
        if (session == null || !recipeId.equals(session.countedRecipe) || ingredient >= session.counts.length) {
            return 0;
        }
        return session.counts[ingredient];
    }
}
