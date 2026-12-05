package cc.cassian.trading;

import static org.junit.jupiter.api.Assertions.*;

import cc.cassian.trading.network.BulkTradePlan;
import org.junit.jupiter.api.Test;

class BulkTradePlanTest {

    @Test
    void onlyOneNineAndTwentySevenAreValid() {
        assertTrue(BulkTradePlan.validStacks(1));
        assertTrue(BulkTradePlan.validStacks(9));
        assertTrue(BulkTradePlan.validStacks(27));
        assertFalse(BulkTradePlan.validStacks(0));
        assertFalse(BulkTradePlan.validStacks(2));
        assertFalse(BulkTradePlan.validStacks(28));
        assertFalse(BulkTradePlan.validStacks(-9));
    }

    @Test
    void targetIsStacksTimesMaxStackSize() {
        assertEquals(576, BulkTradePlan.targetItems(9, 64));
        assertEquals(27, BulkTradePlan.targetItems(27, 1));
    }

    @Test
    void tradesNeededRoundsUpPerStack() {
        assertEquals(9 * 64, BulkTradePlan.tradesNeeded(9, 64, 1));
        assertEquals(9 * 22, BulkTradePlan.tradesNeeded(9, 64, 3));
        assertEquals(9, BulkTradePlan.tradesNeeded(9, 1, 1));
    }

    @Test
    void tradesAreCapped() {
        assertEquals(BulkTradePlan.MAX_TRADES, BulkTradePlan.tradesNeeded(27, 64, 1));
        assertEquals(BulkTradePlan.MAX_TRADES, BulkTradePlan.tradesNeeded(27, 100000, 1));
    }

    @Test
    void zeroCountIsTreatedAsOne() {
        assertEquals(64, BulkTradePlan.tradesNeeded(1, 64, 0));
    }
}
