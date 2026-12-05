package cc.cassian.trading.network;

/** Pure maths for bulk (multi-stack) trades. No Minecraft classes, so it is unit tested. */
public final class BulkTradePlan {
    /** Stack counts the buttons and the server accept. */
    public static final int[] ALLOWED_STACKS = {1, 9, 27};
    /** Hard cap on trades done for one request: 27 stacks of a result that comes 1 per trade. */
    public static final int MAX_TRADES = 27 * 64;

    private BulkTradePlan() {}

    public static boolean validStacks(int stacks) {
        for (int allowed : ALLOWED_STACKS) {
            if (allowed == stacks) {
                return true;
            }
        }
        return false;
    }

    /** How many result items the request is after. */
    public static int targetItems(int stacks, int maxStackSize) {
        return stacks * Math.max(1, maxStackSize);
    }

    /** Trades to run for the request, bounded by {@link #MAX_TRADES}. */
    public static int tradesNeeded(int stacks, int maxStackSize, int resultCount) {
        long perStack = (Math.max(1, maxStackSize) + Math.max(1, resultCount) - 1L) / Math.max(1, resultCount);
        return (int) Math.min(MAX_TRADES, perStack * stacks);
    }
}
