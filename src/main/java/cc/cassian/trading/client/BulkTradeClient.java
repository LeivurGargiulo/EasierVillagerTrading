package cc.cassian.trading.client;

//? fabric {
import cc.cassian.trading.network.BulkTradePayload;
import cc.cassian.trading.network.BulkTradeFlagsPayload;
import cc.cassian.trading.network.BulkTradeSpeedPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client side of the bulk trade packet. */
public final class BulkTradeClient {
    private BulkTradeClient() {}

    /** True when the server we are connected to has this mod (so it understands the packet). */
    public static boolean available() {
        return ClientPlayNetworking.canSend(BulkTradeSpeedPayload.TYPE) || ClientPlayNetworking.canSend(BulkTradePayload.TYPE);
    }

    /** True when the server understands the newest packet (drop flag, single trade, emerald block un-craft). */
    public static boolean availableFlags() {
        return ClientPlayNetworking.canSend(BulkTradeFlagsPayload.TYPE);
    }

    /** @param stacks 1/9/27, or 0 for exactly one trade; @param drop throw the results on the ground. Needs {@link #availableFlags()}. */
    public static void sendFlags(int offerIndex, int stacks, int tradesPerTick, boolean drop) {
        ClientPlayNetworking.send(new BulkTradeFlagsPayload(offerIndex, stacks, tradesPerTick, drop));
    }

    /** @param tradesPerTick the speed to ask for; only servers with the newer packet take it into account. */
    public static void send(int offerIndex, int stacks, int tradesPerTick) {
        if (ClientPlayNetworking.canSend(BulkTradeSpeedPayload.TYPE)) {
            ClientPlayNetworking.send(new BulkTradeSpeedPayload(offerIndex, stacks, tradesPerTick));
        } else {
            ClientPlayNetworking.send(new BulkTradePayload(offerIndex, stacks));
        }
    }
}
//?} else {
/*
public final class BulkTradeClient {
    private BulkTradeClient() {}

    public static boolean available() {
        return false;
    }

    public static boolean availableFlags() {
        return false;
    }

    public static void sendFlags(int offerIndex, int stacks, int tradesPerTick, boolean drop) {}

    public static void send(int offerIndex, int stacks, int tradesPerTick) {}
}
*///?}
