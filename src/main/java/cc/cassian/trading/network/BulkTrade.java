package cc.cassian.trading.network;

import cc.cassian.trading.VillagerTrading;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Server side of a bulk trade: buys several stacks of one offer, through the vanilla {@link MerchantMenu}
 * paths, so xp, reputation, uses and sounds behave exactly like normal trades.
 *
 * <p>A request only queues a job. {@link #tickJobs()} runs once per server tick and does at most
 * the job's trades-per-tick (client request clamped to the server ceiling) per player, so one big request is spread over several ticks
 * instead of stalling the server, and a player can never have more than one job running.
 */
public final class BulkTrade {
    private static final Map<ServerPlayer, Job> JOBS = new HashMap<>();

    private BulkTrade() {}

    private static final class Job {
        final MerchantMenu menu;
        final int offerIndex;
        final int targetItems;
        final int tradesPerTick;
        int tradesLeft;
        int boughtItems = 0;

        Job(MerchantMenu menu, int offerIndex, int targetItems, int tradesLeft, int tradesPerTick) {
            this.menu = menu;
            this.offerIndex = offerIndex;
            this.targetItems = targetItems;
            this.tradesLeft = tradesLeft;
            this.tradesPerTick = tradesPerTick;
        }
    }

    /** Queue a bulk trade at the server's default speed. */
    public static boolean request(ServerPlayer player, int offerIndex, int stacks) {
        return request(player, offerIndex, stacks, 0);
    }

    /**
     * Queue a bulk trade.
     *
     * @param requestedPerTick the speed the client asked for (0 = no preference); clamped to {@code serverMaxTradesPerTick}
     * @return true if it was accepted (valid, and the player has no job running)
     */
    public static boolean request(ServerPlayer player, int offerIndex, int stacks, int requestedPerTick) {
        if (!VillagerTrading.CONFIG.allowBulkTrade || !BulkTradePlan.validStacks(stacks)) {
            return false;
        }
        if (JOBS.containsKey(player) || !(player.containerMenu instanceof MerchantMenu menu) || !menu.stillValid(player)) {
            return false;
        }
        MerchantOffers offers = menu.getOffers();
        if (offers == null || offerIndex < 0 || offerIndex >= offers.size()) {
            return false;
        }
        ItemStack result = offers.get(offerIndex).getResult();
        JOBS.put(player, new Job(menu, offerIndex,
                BulkTradePlan.targetItems(stacks, result.getMaxStackSize()),
                BulkTradePlan.tradesNeeded(stacks, result.getMaxStackSize(), result.getCount()),
                BulkTradePlan.effectiveTradesPerTick(requestedPerTick,
                        VillagerTrading.CONFIG.serverTradesPerTick, VillagerTrading.CONFIG.serverMaxTradesPerTick)));
        return true;
    }

    public static boolean hasJob(ServerPlayer player) {
        return JOBS.containsKey(player);
    }

    /** Drop every queued job (used on shutdown and by the self test). */
    public static void clearJobs() {
        JOBS.clear();
    }

    /** Run one tick of every job. Call once per server tick. */
    public static void tickJobs() {
        if (JOBS.isEmpty()) {
            return;
        }
        List<ServerPlayer> finished = new ArrayList<>();
        for (Iterator<Map.Entry<ServerPlayer, Job>> it = JOBS.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<ServerPlayer, Job> entry = it.next();
            ServerPlayer player = entry.getKey();
            Job job = entry.getValue();
            // The player left, closed the screen or walked away: just stop.
            if (player.isRemoved() || player.containerMenu != job.menu || !job.menu.stillValid(player)) {
                it.remove();
                continue;
            }
            if (!step(player, job, job.tradesPerTick)) {
                giveBackInputs(player, job.menu);
                finished.add(player);
            }
            job.menu.broadcastChanges();
        }
        finished.forEach(JOBS::remove);
    }

    /** Do up to {@code maxTrades} trades of the job. @return true if the job should keep going. */
    private static boolean step(ServerPlayer player, Job job, int maxTrades) {
        MerchantMenu menu = job.menu;
        MerchantOffers offers = menu.getOffers();
        if (offers == null || job.offerIndex >= offers.size()) {
            return false;
        }
        MerchantOffer offer = offers.get(job.offerIndex);
        for (int i = 0; i < maxTrades; i++) {
            if (job.tradesLeft <= 0 || job.boughtItems >= job.targetItems || offer.isOutOfStock()) {
                return false;
            }
            menu.setSelectionHint(job.offerIndex);
            menu.tryMoveItems(job.offerIndex);
            ItemStack out = menu.getSlot(2).getItem();
            if (out.isEmpty()) {
                return false; // not enough cost items
            }
            int count = out.getCount();
            if (menu.quickMoveStack(player, 2).isEmpty()) {
                return false; // no room for the result
            }
            job.boughtItems += count;
            job.tradesLeft--;
        }
        return job.tradesLeft > 0 && job.boughtItems < job.targetItems;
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
