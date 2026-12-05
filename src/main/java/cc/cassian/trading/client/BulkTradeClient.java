package cc.cassian.trading.client;

//? fabric {
import cc.cassian.trading.network.BulkTradePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Client side of the bulk trade packet. */
public final class BulkTradeClient {
    private BulkTradeClient() {}

    /** True when the server we are connected to has this mod (so it understands the packet). */
    public static boolean available() {
        return ClientPlayNetworking.canSend(BulkTradePayload.TYPE);
    }

    public static void send(int offerIndex, int stacks) {
        ClientPlayNetworking.send(new BulkTradePayload(offerIndex, stacks));
    }
}
//?} else {
/*
public final class BulkTradeClient {
    private BulkTradeClient() {}

    public static boolean available() {
        return false;
    }

    public static void send(int offerIndex, int stacks) {}
}
*///?}
