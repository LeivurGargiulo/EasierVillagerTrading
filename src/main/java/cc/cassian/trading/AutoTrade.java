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

    Result trade(int tradeIndex);
}
