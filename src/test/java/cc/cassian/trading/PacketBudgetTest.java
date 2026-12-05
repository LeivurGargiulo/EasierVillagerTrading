package cc.cassian.trading;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PacketBudgetTest {

    @Test
    void notExhaustedUntilTheLimit() {
        PacketBudget b = new PacketBudget();
        b.spend(19);
        assertFalse(b.exhausted(20));
        b.spend(1);
        assertTrue(b.exhausted(20));
    }

    @Test
    void resetStartsANewTick() {
        PacketBudget b = new PacketBudget();
        b.spend(50);
        assertTrue(b.exhausted(20));
        b.reset();
        assertEquals(0, b.spent());
        assertFalse(b.exhausted(20));
    }

    @Test
    void limitIsClamped() {
        assertEquals(PacketBudget.MIN_LIMIT, PacketBudget.clampLimit(0));
        assertEquals(PacketBudget.MIN_LIMIT, PacketBudget.clampLimit(-5));
        assertEquals(PacketBudget.MAX_LIMIT, PacketBudget.clampLimit(100000));
        assertEquals(20, PacketBudget.clampLimit(20));
    }

    @Test
    void aZeroLimitStillLetsTradingWorkButIsTight() {
        PacketBudget b = new PacketBudget();
        b.spend(PacketBudget.MIN_LIMIT - 1);
        assertFalse(b.exhausted(0));
        b.spend(1);
        assertTrue(b.exhausted(0));
    }
}
