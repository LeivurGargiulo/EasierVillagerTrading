//? fabric {
package cc.cassian.trading.network;

import cc.cassian.trading.VillagerTrading;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client to server: buy {@code stacks} stacks of offer {@code offerIndex} in the open merchant screen. */
public record BulkTradePayload(int offerIndex, int stacks) implements CustomPacketPayload {
    public static final Type<BulkTradePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(VillagerTrading.MOD_ID, "bulk_trade_v2"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BulkTradePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BulkTradePayload::offerIndex,
            ByteBufCodecs.VAR_INT, BulkTradePayload::stacks,
            BulkTradePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//?}
