//? fabric {
package cc.cassian.trading.fabric;

import cc.cassian.trading.VillagerTrading;
import cc.cassian.trading.network.BulkTrade;
import cc.cassian.trading.network.BulkTradePayload;
import net.fabricmc.api.ModInitializer;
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
                BulkTrade.perform(context.player(), payload.offerIndex(), payload.stacks()));
        VillagerTrading.init();
    }
}
//?}
