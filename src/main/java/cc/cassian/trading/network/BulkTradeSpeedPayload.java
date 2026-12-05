//? fabric {
package cc.cassian.trading.network;

import cc.cassian.trading.VillagerTrading;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Like {@link BulkTradePayload}, plus the speed the client would like (trades per tick). The server clamps it
 * to its own ceiling. A separate packet type, so old servers simply do not know it and the client falls back.
 */
public record BulkTradeSpeedPayload(int offerIndex, int stacks, int tradesPerTick) implements CustomPacketPayload {
    public static final Type<BulkTradeSpeedPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(VillagerTrading.MOD_ID, "bulk_trade_speed_v2"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BulkTradeSpeedPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BulkTradeSpeedPayload::offerIndex,
            ByteBufCodecs.VAR_INT, BulkTradeSpeedPayload::stacks,
            ByteBufCodecs.VAR_INT, BulkTradeSpeedPayload::tradesPerTick,
            BulkTradeSpeedPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//?}
