package cc.cassian.trading.selftest;

import cc.cassian.trading.network.BulkTrade;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Headless check of the server side of bulk trades. Run with {@code ./gradlew :26.3-fabric:runSelfTest}.
 * Prints SELFTEST PASS / SELFTEST FAIL lines and stops the server.
 */
public final class BulkTradeSelfTest implements ModInitializer {

    private int failures = 0;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                run(server);
            } catch (Throwable t) {
                t.printStackTrace();
                failures++;
            }
            System.out.println(failures == 0 ? "SELFTEST PASS" : "SELFTEST FAIL (" + failures + ")");
            server.halt(false);
        });
    }

    private void check(String name, boolean ok) {
        System.out.println((ok ? "  ok   " : "  FAIL ") + name);
        if (!ok) {
            failures++;
        }
    }

    private static int count(ServerPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    /** A fresh villager with one 1 emerald -> 1 wheat offer, and a player trading with it. */
    private record Setup(ServerPlayer player, MerchantOffer offer) {}

    private Setup open(MinecraftServer server, int emeralds, int maxUses) {
        ServerLevel level = server.overworld();
        ServerPlayer player = FakePlayer.get(level);
        BulkTrade.clearJobs();
        player.getInventory().clearContent();
        player.getInventory().add(new ItemStack(Items.EMERALD, 0)); // no-op, keeps the API warm
        int remaining = emeralds;
        while (remaining > 0) {
            int n = Math.min(64, remaining);
            player.getInventory().add(new ItemStack(Items.EMERALD, n));
            remaining -= n;
        }
        Villager villager = EntityTypes.VILLAGER.create(level, EntitySpawnReason.COMMAND);
        MerchantOffer offer = new MerchantOffer(new ItemCost(Items.EMERALD, 1), new ItemStack(Items.WHEAT, 1), maxUses, 0, 0f);
        // overrideOffers is a no-op on a server villager, so edit its live offer list.
        MerchantOffers offers = villager.getOffers();
        offers.clear();
        offers.add(offer);
        villager.setTradingPlayer(player);
        // FakePlayer does not open menus through the normal path, so build the menu by hand.
        MerchantMenu menu = new MerchantMenu(1, player.getInventory(), villager);
        player.containerMenu = menu;
        return new Setup(player, offer);
    }

    /** Run the queued job to the end, ticking like the server does. @return the number of ticks it took. */
    private static int drain(ServerPlayer player) {
        int ticks = 0;
        while (BulkTrade.hasJob(player) && ticks < 10_000) {
            BulkTrade.tickJobs();
            ticks++;
        }
        return ticks;
    }

    private void run(MinecraftServer server) {
        System.out.println("== bulk trade self test ==");
        int perTick = cc.cassian.trading.VillagerTrading.CONFIG.serverTradesPerTick;

        // 9 stacks, spread over ticks.
        Setup s = open(server, 640, 100000);
        check("menu is a MerchantMenu", s.player().containerMenu instanceof MerchantMenu);
        check("request accepted", BulkTrade.request(s.player(), 0, 9));
        check("a second request while one is running is refused", !BulkTrade.request(s.player(), 0, 9));
        BulkTrade.tickJobs();
        int afterOneTick = count(s.player(), Items.WHEAT);
        check("one tick does at most serverTradesPerTick trades (" + afterOneTick + " <= " + perTick + ")",
                afterOneTick > 0 && afterOneTick <= perTick);
        int ticks = 1 + drain(s.player());
        int expectedTicks = (576 + perTick - 1) / perTick;
        check("9 stacks spread over " + expectedTicks + " ticks (" + ticks + ")", ticks >= expectedTicks && ticks <= expectedTicks + 1);
        check("9 stacks: 576 wheat in inventory (" + count(s.player(), Items.WHEAT) + ")", count(s.player(), Items.WHEAT) == 576);
        check("9 stacks: 64 emeralds left (" + count(s.player(), Items.EMERALD) + ")", count(s.player(), Items.EMERALD) == 64);
        check("offer uses went up (" + s.offer().getUses() + ")", s.offer().getUses() == 576);
        check("payment slots empty", s.player().containerMenu.getSlot(0).getItem().isEmpty()
                && s.player().containerMenu.getSlot(1).getItem().isEmpty());
        check("job is gone", !BulkTrade.hasJob(s.player()));

        // 27 stacks: the hard cap on trades per request.
        s = open(server, 4000, 100000);
        check("27 stacks accepted", BulkTrade.request(s.player(), 0, 27));
        ticks = drain(s.player());
        check("27 stacks: 1728 wheat (" + count(s.player(), Items.WHEAT) + ")", count(s.player(), Items.WHEAT) == 1728);
        check("27 stacks never does more than " + perTick + " trades a tick (" + ticks + " ticks)",
                ticks >= (1728 + perTick - 1) / perTick);

        // The client can ask for more speed, but never beyond the server ceiling.
        var cfg = cc.cassian.trading.VillagerTrading.CONFIG;
        int oldCeiling = cfg.serverMaxTradesPerTick;
        cfg.serverMaxTradesPerTick = 100;
        s = open(server, 4000, 100000);
        check("fast request accepted", BulkTrade.request(s.player(), 0, 27, 2048));
        BulkTrade.tickJobs();
        check("asking for 2048 per tick with a ceiling of 100 does 100 (" + count(s.player(), Items.WHEAT) + ")",
                count(s.player(), Items.WHEAT) == 100);
        drain(s.player());

        // With the ceiling raised, x27 can be done in a single tick. Time it, to see the cost of "instant".
        cfg.serverMaxTradesPerTick = 2048;
        s = open(server, 4000, 100000);
        check("instant request accepted", BulkTrade.request(s.player(), 0, 27, 2048));
        long start = System.nanoTime();
        BulkTrade.tickJobs();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("  info 1728 trades in a single tick took " + ms + " ms (a tick is 50 ms)");
        check("x27 done in one tick (" + count(s.player(), Items.WHEAT) + ")", count(s.player(), Items.WHEAT) == 1728);
        check("job finished in that one tick", !BulkTrade.hasJob(s.player()));
        cfg.serverMaxTradesPerTick = oldCeiling;

        // Not enough emeralds: stops cleanly after using what it has.
        s = open(server, 10, 100000);
        BulkTrade.request(s.player(), 0, 1);
        drain(s.player());
        check("short on emeralds: 10 wheat (" + count(s.player(), Items.WHEAT) + ")", count(s.player(), Items.WHEAT) == 10);
        check("short on emeralds: nothing left in the input slots", s.player().containerMenu.getSlot(0).getItem().isEmpty());

        // Out of stock: stops after maxUses.
        s = open(server, 640, 5);
        BulkTrade.request(s.player(), 0, 9);
        drain(s.player());
        check("out of stock: 5 wheat (" + count(s.player(), Items.WHEAT) + ")", count(s.player(), Items.WHEAT) == 5);

        // Closing the menu cancels the job.
        s = open(server, 640, 100000);
        BulkTrade.request(s.player(), 0, 9);
        BulkTrade.tickJobs();
        s.player().containerMenu = s.player().inventoryMenu;
        BulkTrade.tickJobs();
        check("closing the screen cancels the job", !BulkTrade.hasJob(s.player()));
        int wheat = count(s.player(), Items.WHEAT);
        BulkTrade.tickJobs();
        check("nothing more is traded after closing (" + wheat + ")", count(s.player(), Items.WHEAT) == wheat);

        // Invalid requests are ignored, and never throw.
        s = open(server, 64, 100000);
        check("bad stack count refused", !BulkTrade.request(s.player(), 0, 5));
        check("bad offer index refused", !BulkTrade.request(s.player(), 7, 1));
        check("negative offer index refused", !BulkTrade.request(s.player(), -1, 1));
        BulkTrade.clearJobs();
    }
}
