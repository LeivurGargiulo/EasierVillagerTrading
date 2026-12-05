package cc.cassian.trading.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

/**
 * Server side "un-craft": when an offer costs emeralds and the player is short, emerald blocks in the inventory are
 * turned into emeralds (1 block = 9, only as many blocks as needed, the rest of the emeralds stay in the inventory).
 * All or nothing: if the emeralds do not fit, the inventory is put back exactly as it was.
 */
public final class EmeraldBlocks {
    private EmeraldBlocks() {}

    public static final int PER_BLOCK = 9;

    /**
     * @return how many blocks to convert: 0 if no conversion is needed, -1 if the blocks cannot cover the shortage
     */
    public static int blocksToConvert(int required, int emeraldsHave, int blocksHave) {
        int missing = required - emeraldsHave;
        if (missing <= 0) return 0;
        int blocks = (missing + PER_BLOCK - 1) / PER_BLOCK;
        return blocks <= blocksHave ? blocks : -1;
    }

    /** Converts blocks for this offer if needed. @return true if it converted something. */
    public static boolean prepare(ServerPlayer player, MerchantMenu menu, MerchantOffer offer) {
        int required = emeralds(offer.getCostA()) + emeralds(offer.getCostB());
        if (required <= 0) return false;
        Inventory inv = player.getInventory();
        int have = menu.getSlot(0).getItem().is(Items.EMERALD) ? menu.getSlot(0).getItem().getCount() : 0;
        have += menu.getSlot(1).getItem().is(Items.EMERALD) ? menu.getSlot(1).getItem().getCount() : 0;
        int blocks = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.EMERALD)) have += s.getCount();
            else if (s.is(Items.EMERALD_BLOCK)) blocks += s.getCount();
        }
        int n = blocksToConvert(required, have, blocks);
        if (n <= 0) return false;

        ItemStack[] snapshot = new ItemStack[36];
        for (int i = 0; i < 36; i++) snapshot[i] = inv.getItem(i).copy();

        int left = n;
        for (int i = 35; i >= 0 && left > 0; i--) { // take from the end so the hotbar keeps its blocks last
            ItemStack s = inv.getItem(i);
            if (!s.is(Items.EMERALD_BLOCK)) continue;
            int take = Math.min(left, s.getCount());
            s.shrink(take);
            left -= take;
            if (s.isEmpty()) inv.setItem(i, ItemStack.EMPTY);
        }
        int toAdd = n * PER_BLOCK;
        boolean fitted = left == 0;
        while (fitted && toAdd > 0) {
            ItemStack chunk = new ItemStack(Items.EMERALD, Math.min(64, toAdd));
            int size = chunk.getCount();
            if (!inv.add(chunk) || !chunk.isEmpty()) {
                fitted = false;
                break;
            }
            toAdd -= size;
        }
        if (!fitted) {
            for (int i = 0; i < 36; i++) inv.setItem(i, snapshot[i]);
            return false;
        }
        inv.setChanged();
        return true;
    }

    private static int emeralds(ItemStack cost) {
        return cost.is(Items.EMERALD) ? cost.getCount() : 0;
    }
}
