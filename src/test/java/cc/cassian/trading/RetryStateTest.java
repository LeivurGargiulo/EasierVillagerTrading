package cc.cassian.trading;

import static org.junit.jupiter.api.Assertions.*;

import cc.cassian.trading.AutoTrade.Result;
import org.junit.jupiter.api.Test;

class RetryStateTest {

    @Test
    void inactiveNeverTrades() {
        RetryState s = new RetryState();
        assertFalse(s.shouldTrade(0, 1, false));
    }

    @Test
    void firesEveryDelayTicks() {
        RetryState s = new RetryState();
        s.start(2);
        assertTrue(s.shouldTrade(2, 3, false)); // first attempt is immediate
        assertFalse(s.shouldTrade(2, 3, false));
        assertFalse(s.shouldTrade(2, 3, false));
        assertTrue(s.shouldTrade(2, 3, false));
        assertFalse(s.shouldTrade(2, 3, false));
    }

    @Test
    void doesNotCountOrFireWhileBusy() {
        RetryState s = new RetryState();
        s.start(0);
        assertTrue(s.shouldTrade(0, 2, false));
        // Busy ticks are not counted: the next attempt still needs a full delay afterwards.
        for (int i = 0; i < 10; i++) {
            assertFalse(s.shouldTrade(0, 2, true));
        }
        assertFalse(s.shouldTrade(0, 2, false));
        assertTrue(s.shouldTrade(0, 2, false));
    }

    @Test
    void stopsWhenSelectedOfferChanges() {
        RetryState s = new RetryState();
        s.start(1);
        assertFalse(s.shouldTrade(4, 1, false));
        assertFalse(s.isActive());
    }

    @Test
    void stopResultStops() {
        RetryState s = new RetryState();
        s.start(0);
        s.report(Result.STOP, 600);
        assertFalse(s.isActive());
    }

    @Test
    void outOfStockKeepsWaitingAndSlowsDown() {
        RetryState s = new RetryState();
        s.start(0);
        assertTrue(s.shouldTrade(0, 1, false)); // the immediate first attempt
        s.report(Result.WAIT, 0);
        assertTrue(s.isActive());
        for (int i = 0; i < RetryState.WAIT_INTERVAL - 1; i++) {
            assertFalse(s.shouldTrade(0, 1, false));
        }
        assertTrue(s.shouldTrade(0, 1, false));
    }

    @Test
    void outOfStockTimesOut() {
        RetryState s = new RetryState();
        s.start(0);
        int timeout = RetryState.WAIT_INTERVAL * 3;
        s.report(Result.WAIT, timeout);
        s.report(Result.WAIT, timeout);
        assertTrue(s.isActive());
        s.report(Result.WAIT, timeout);
        assertFalse(s.isActive());
    }

    @Test
    void zeroTimeoutNeverGivesUp() {
        RetryState s = new RetryState();
        s.start(0);
        for (int i = 0; i < 10_000; i++) {
            s.report(Result.WAIT, 0);
        }
        assertTrue(s.isActive());
    }

    @Test
    void restockResetsWaiting() {
        RetryState s = new RetryState();
        s.start(0);
        s.report(Result.WAIT, 60);
        s.report(Result.WAIT, 60);
        s.report(Result.TRADED, 60);
        s.report(Result.WAIT, 60);
        assertTrue(s.isActive());
    }
}
