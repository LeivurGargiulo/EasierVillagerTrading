package cc.cassian.trading.network;

/** Pure maths for bulk (multi-stack) trades. No Minecraft classes, so it is unit tested. */
public final class BulkTradePlan {
    /** Stack counts the buttons and the server accept. */
    public static final int[] ALLOWED_STACKS = {1, 9, 27};
    /** Hard cap on trades done for one request: 27 stacks of a result that comes 1 per trade. */
    public static final int MAX_TRADES = 27 * 64;

    /** Absolute upper bound for any trades-per-tick setting (a full 27-stack request is 1728 trades). */
    public static final int ABSOLUTE_MAX_TRADES_PER_TICK = 2048;

    /** Stack count 0 in the newest packet means exactly one trade. */
    public static final int SINGLE_TRADE = 0;

    private BulkTradePlan() {}

    /**
     * Trades per tick a server will actually do for a request.
     *
     * @param requested the speed the client asked for (0 = no preference, an older client)
     * @param serverDefault the server's own default speed, used when nothing was requested
     * @param serverCeiling the most the server owner allows, whatever the client asks for
     */
    public static int effectiveTradesPerTick(int requested, int serverDefault, int serverCeiling) {
        int ceiling = Math.max(1, Math.min(ABSOLUTE_MAX_TRADES_PER_TICK, serverCeiling));
        int wanted = requested > 0 ? requested : serverDefault;
        return Math.max(1, Math.min(ceiling, wanted));
    }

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
