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
        BulkTrade.clearCooldown(player);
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

    private void run(MinecraftServer server) {
        System.out.println("== bulk trade self test ==");

        Setup s = open(server, 640, 100000);
        check("menu is a MerchantMenu", s.player().containerMenu instanceof MerchantMenu);
        int trades = BulkTrade.perform(s.player(), 0, 9);
        check("9 stacks: 576 trades done (" + trades + ")", trades == 576);
        check("9 stacks: 576 wheat in inventory (" + count(s.player(), Items.WHEAT) + ")", count(s.player(), Items.WHEAT) == 576);
        check("9 stacks: 64 emeralds left (" + count(s.player(), Items.EMERALD) + ")", count(s.player(), Items.EMERALD) == 64);
        check("offer uses went up (" + s.offer().getUses() + ")", s.offer().getUses() == 576);
        check("payment slots empty", s.player().containerMenu.getSlot(0).getItem().isEmpty()
                && s.player().containerMenu.getSlot(1).getItem().isEmpty());

        // Not enough emeralds: stops cleanly after using what it has.
        s = open(server, 10, 100000);
        trades = BulkTrade.perform(s.player(), 0, 1);
        check("short on emeralds: 10 trades (" + trades + ")", trades == 10);
        check("short on emeralds: nothing left over in the input slots", s.player().containerMenu.getSlot(0).getItem().isEmpty());

        // Out of stock: stops after maxUses.
        s = open(server, 640, 5);
        trades = BulkTrade.perform(s.player(), 0, 9);
        check("out of stock: 5 trades (" + trades + ")", trades == 5);

        // Cooldown: a second request in the same tick is ignored.
        s = open(server, 640, 100000);
        check("first request works", BulkTrade.perform(s.player(), 0, 1) == 64);
        check("immediate second request hits the cooldown", BulkTrade.perform(s.player(), 0, 1) == 0);

        // Invalid requests are ignored, and never throw.
        s = open(server, 64, 100000);
        check("bad stack count ignored", BulkTrade.perform(s.player(), 0, 5) == 0);
        check("bad offer index ignored", BulkTrade.perform(s.player(), 7, 1) == 0);
        check("negative offer index ignored", BulkTrade.perform(s.player(), -1, 1) == 0);
    }
}
