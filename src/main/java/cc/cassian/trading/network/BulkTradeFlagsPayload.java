//? fabric {
package cc.cassian.trading.network;

import cc.cassian.trading.VillagerTrading;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Newest bulk packet: like {@link BulkTradeSpeedPayload} plus {@code drop} (throw the results on the ground) and
 * {@code stacks == 0} meaning exactly one trade. Older servers do not know it and the client falls back.
 */
public record BulkTradeFlagsPayload(int offerIndex, int stacks, int tradesPerTick, boolean drop) implements CustomPacketPayload {
    public static final Type<BulkTradeFlagsPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(VillagerTrading.MOD_ID, "bulk_trade_flags_v2"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BulkTradeFlagsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BulkTradeFlagsPayload::offerIndex,
            ByteBufCodecs.VAR_INT, BulkTradeFlagsPayload::stacks,
            ByteBufCodecs.VAR_INT, BulkTradeFlagsPayload::tradesPerTick,
            ByteBufCodecs.BOOL, BulkTradeFlagsPayload::drop,
            BulkTradeFlagsPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//?}
