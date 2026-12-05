package cc.cassian.trading;

/**
 *
 * @author gbl
 */
public interface AutoTrade {
    enum Result {
        /** Traded (or is waiting for the server); keep going. */
        TRADED,
        /** The offer is out of stock, but could restock. Not a reason to stop retrying. */
        WAIT,
        /** No further trade is possible (missing input items, or no room for the result). */
        STOP
    }

    /** Do a single trade. */
    int ONE = 1;
    /** Trade until one stack of the result item has been bought. */
    int STACK = -1;
    /** Trade as often as the (client side) state allows. */
    int ALL = Integer.MAX_VALUE;

    /** How many trades it takes to get one full stack of a result item. */
    static int tradesForStack(int maxStackSize, int resultCount) {
        return Math.max(1, (maxStackSize + Math.max(1, resultCount) - 1) / Math.max(1, resultCount));
    }

    /** True while the drop key is held (results are thrown on the ground, so the client path must be used). */
    boolean isDropHeld();

    /** Call at the start of every client tick: resets the per-tick packet budget. */
    void beginTick();

    /** Count packets sent outside {@link #trade} (select / slot clicks) against this tick's budget. */
    void notePackets(int count);

    /** True if the last {@link #trade} call stopped because this tick's packet budget ran out. */
    boolean budgetExhausted();

    /** How many trades the last {@link #trade} call actually did. */
    int lastTradeCount();

    /** Trades needed for one stack of the result of this offer. */
    int stackTrades(int tradeIndex);

    /** @param limit {@link #ONE}, {@link #STACK}, {@link #ALL} or an exact number of trades. */
    Result trade(int tradeIndex, int limit);
}
