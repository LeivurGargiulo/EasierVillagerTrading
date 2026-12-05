package cc.cassian.trading;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cc.cassian.trading.network.EmeraldBlocks;
import org.junit.jupiter.api.Test;

class EmeraldBlocksTest {
    @Test
    void noConversionWhenEnoughEmeralds() {
        assertEquals(0, EmeraldBlocks.blocksToConvert(5, 5, 3));
        assertEquals(0, EmeraldBlocks.blocksToConvert(5, 40, 0));
    }

    @Test
    void oneBlockCoversUpToNineMissing() {
        assertEquals(1, EmeraldBlocks.blocksToConvert(10, 1, 4)); // missing 9
        assertEquals(1, EmeraldBlocks.blocksToConvert(3, 0, 1));
    }

    @Test
    void roundsUpToWholeBlocks() {
        assertEquals(3, EmeraldBlocks.blocksToConvert(20, 1, 4)); // missing 19 = 2.1 blocks, rounds up
    }

    @Test
    void notEnoughBlocksMeansNoConversion() {
        assertEquals(-1, EmeraldBlocks.blocksToConvert(100, 1, 2));
        assertEquals(-1, EmeraldBlocks.blocksToConvert(1, 0, 0));
    }
}
