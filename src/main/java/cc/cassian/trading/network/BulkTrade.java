package cc.cassian.trading.network;

import cc.cassian.trading.VillagerTrading;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Server side of a bulk trade: buys several stacks of one offer in a single go, through the vanilla
 * {@link MerchantMenu} paths, so xp, reputation, uses and sounds behave exactly like normal trades.
 */
public final class BulkTrade {
    /** Ticks between two accepted requests from the same player. */
    private static final int COOLDOWN_TICKS = 2;
    private static final Map<ServerPlayer, Integer> LAST_REQUEST = new WeakHashMap<>();

    private BulkTrade() {}

    /** Forget the cooldown of a player (used by the headless self test). */
    public static void clearCooldown(ServerPlayer player) {
        LAST_REQUEST.remove(player);
    }

    /** @return the number of trades done. */
    public static int perform(ServerPlayer player, int offerIndex, int stacks) {
        if (!VillagerTrading.CONFIG.allowBulkTrade || !BulkTradePlan.validStacks(stacks)) {
            return 0;
        }
        if (!(player.containerMenu instanceof MerchantMenu menu)) {
            return 0;
        }
        MerchantOffers offers = menu.getOffers();
        if (offers == null || offerIndex < 0 || offerIndex >= offers.size()) {
            return 0;
        }
        int now = player.level().getServer().getTickCount();
        Integer last = LAST_REQUEST.get(player);
        if (last != null && now - last < COOLDOWN_TICKS) {
            return 0;
        }
        LAST_REQUEST.put(player, now);

        MerchantOffer offer = offers.get(offerIndex);
        ItemStack result = offer.getResult();
        int target = BulkTradePlan.targetItems(stacks, result.getMaxStackSize());
        int maxTrades = BulkTradePlan.tradesNeeded(stacks, result.getMaxStackSize(), result.getCount());

        giveBackInputs(player, menu);
        int bought = 0;
        int trades = 0;
        while (trades < maxTrades && bought < target && !offer.isOutOfStock()) {
            menu.setSelectionHint(offerIndex);
            menu.tryMoveItems(offerIndex);
            ItemStack out = menu.getSlot(2).getItem();
            if (out.isEmpty()) {
                break; // not enough cost items
            }
            int count = out.getCount();
            if (menu.quickMoveStack(player, 2).isEmpty()) {
                break; // no room for the result
            }
            bought += count;
            trades++;
        }
        giveBackInputs(player, menu);
        menu.broadcastChanges();
        return trades;
    }

    /** Move whatever sits in the two payment slots back into the inventory. */
    private static void giveBackInputs(ServerPlayer player, MerchantMenu menu) {
        for (int slot = 0; slot <= 1; slot++) {
            if (!menu.getSlot(slot).getItem().isEmpty()) {
                menu.quickMoveStack(player, slot);
            }
        }
    }
}
