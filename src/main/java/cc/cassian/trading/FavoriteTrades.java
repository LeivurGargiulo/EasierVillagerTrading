package cc.cassian.trading;

import java.util.ArrayList;
import java.util.List;

/**
 * Favorite trades, identified by a stable key string. No Minecraft classes, so it is unit tested.
 * The key is built by the caller from the offer's base costs and result (never uses / demand / discounts).
 */
public final class FavoriteTrades {
    private FavoriteTrades() {}

    public static String key(String costA, String costB, String result) {
        return costA + "|" + (costB == null ? "" : costB) + "|" + result;
    }

    /** Flips {@code key} in {@code favorites}. Returns true when it is now a favorite. */
    public static boolean toggle(List<String> favorites, String key) {
        if (favorites.remove(key)) {
            return false;
        }
        favorites.add(key);
        return true;
    }

    /** Indexes (into {@code offerKeys}) of the offers that are favorites, in offer order. */
    public static List<Integer> matches(List<String> favorites, List<String> offerKeys) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < offerKeys.size(); i++) {
            if (favorites.contains(offerKeys.get(i))) {
                out.add(i);
            }
        }
        return out;
    }
}
