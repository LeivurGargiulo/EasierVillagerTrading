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

    @Test
    void clientSpeedIsClampedToTheServerCeiling() {
        assertEquals(256, BulkTradePlan.effectiveTradesPerTick(2048, 48, 256));
        assertEquals(100, BulkTradePlan.effectiveTradesPerTick(100, 48, 256));
    }

    @Test
    void noRequestUsesTheServerDefault() {
        assertEquals(48, BulkTradePlan.effectiveTradesPerTick(0, 48, 256));
        assertEquals(10, BulkTradePlan.effectiveTradesPerTick(0, 48, 10));
    }

    @Test
    void instantNeedsTheCeilingRaised() {
        assertEquals(2048, BulkTradePlan.effectiveTradesPerTick(2048, 48, 2048));
        assertEquals(2048, BulkTradePlan.effectiveTradesPerTick(2048, 48, 100000));
    }

    @Test
    void speedIsAlwaysAtLeastOne() {
        assertEquals(1, BulkTradePlan.effectiveTradesPerTick(-5, -5, -5));
        assertEquals(1, BulkTradePlan.effectiveTradesPerTick(0, 0, 0));
    }
}
