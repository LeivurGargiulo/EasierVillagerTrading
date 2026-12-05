//? fabric {
package cc.cassian.trading.fabric;

import cc.cassian.trading.VillagerTrading;
import cc.cassian.trading.network.BulkTrade;
import cc.cassian.trading.network.BulkTradePayload;
import cc.cassian.trading.network.BulkTradeFlagsPayload;
import cc.cassian.trading.network.BulkTradeSpeedPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Common entrypoint (client and dedicated server): registers the bulk trade packet. */
public final class VillagerTradingMain implements ModInitializer {

    @Override
    public void onInitialize() {
        //? if >26 {
        PayloadTypeRegistry.serverboundPlay().register(BulkTradePayload.TYPE, BulkTradePayload.CODEC);
        //?} else {
        /*PayloadTypeRegistry.playC2S().register(BulkTradePayload.TYPE, BulkTradePayload.CODEC);
        *///?}
        ServerPlayNetworking.registerGlobalReceiver(BulkTradePayload.TYPE, (payload, context) ->
                BulkTrade.request(context.player(), payload.offerIndex(), payload.stacks()));
        // Newer packet: the client also says how fast it wants the trades done.
        //? if >26 {
        PayloadTypeRegistry.serverboundPlay().register(BulkTradeSpeedPayload.TYPE, BulkTradeSpeedPayload.CODEC);
        //?} else {
        /*PayloadTypeRegistry.playC2S().register(BulkTradeSpeedPayload.TYPE, BulkTradeSpeedPayload.CODEC);
        *///?}
        ServerPlayNetworking.registerGlobalReceiver(BulkTradeSpeedPayload.TYPE, (payload, context) ->
                BulkTrade.request(context.player(), payload.offerIndex(), payload.stacks(), payload.tradesPerTick()));
        // Newest packet: drop flag + single trade.
        //? if >26 {
        PayloadTypeRegistry.serverboundPlay().register(BulkTradeFlagsPayload.TYPE, BulkTradeFlagsPayload.CODEC);
        //?} else {
        /*PayloadTypeRegistry.playC2S().register(BulkTradeFlagsPayload.TYPE, BulkTradeFlagsPayload.CODEC);
        *///?}
        ServerPlayNetworking.registerGlobalReceiver(BulkTradeFlagsPayload.TYPE, (payload, context) ->
                BulkTrade.request(context.player(), payload.offerIndex(), payload.stacks(), payload.tradesPerTick(),
                        payload.drop(), true));
        ServerTickEvents.END_SERVER_TICK.register(server -> BulkTrade.tickJobs());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> BulkTrade.clearJobs());
        VillagerTrading.init();
    }
}
//?}
