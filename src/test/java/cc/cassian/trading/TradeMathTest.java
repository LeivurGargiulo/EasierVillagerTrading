package cc.cassian.trading;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TradeMathTest {

    @Test
    void stackOfSingleItemsTakesSixtyFourTrades() {
        assertEquals(64, AutoTrade.tradesForStack(64, 1));
    }

    @Test
    void roundsUp() {
        assertEquals(22, AutoTrade.tradesForStack(64, 3));
    }

    @Test
    void unstackableItemIsOneTrade() {
        assertEquals(1, AutoTrade.tradesForStack(1, 1));
    }

    @Test
    void resultBiggerThanStackStillTradesOnce() {
        assertEquals(1, AutoTrade.tradesForStack(16, 64));
    }

    @Test
    void zeroCountIsTreatedAsOne() {
        assertEquals(64, AutoTrade.tradesForStack(64, 0));
    }
}
