package cc.cassian.trading;

import static org.junit.jupiter.api.Assertions.*;

import cc.cassian.trading.config.DecraftConfig;
import cc.cassian.trading.network.EmeraldBlocks;
import org.junit.jupiter.api.Test;

class DecraftConfigTest {
    @Test
    void defaultIsIronOnly() {
        var list = DecraftConfig.parse(DecraftConfig.defaultJson());
        assertEquals(1, list.size());
        assertEquals("minecraft:iron_ingot", list.get(0).item());
        assertEquals("minecraft:iron_block", list.get(0).block());
        assertEquals(9, list.get(0).per());
    }

    @Test
    void customEntriesAndDifferentPer() {
        var list = DecraftConfig.parse("{\"entries\":[{\"item\":\"minecraft:gold_ingot\",\"block\":\"minecraft:gold_block\",\"per\":9},"
                + "{\"item\":\"mod:thing\",\"block\":\"mod:thing_block\",\"per\":4}]}");
        assertEquals(2, list.size());
        assertEquals(4, list.get(1).per());
    }

    @Test
    void brokenFileIsNull() {
        assertNull(DecraftConfig.parse("{ not json"));
        assertNull(DecraftConfig.parse("{\"entries\": 5}"));
        assertNull(DecraftConfig.parse(""));
    }

    @Test
    void badEntriesAreDropped() {
        var list = DecraftConfig.parse("{\"entries\":[{\"item\":\"a:b\",\"block\":\"a:c\",\"per\":1},"
                + "{\"item\":\"a:b\",\"per\":9},{\"item\":\"a:b\",\"block\":\"a:c\",\"per\":9}]}");
        assertEquals(1, list.size());
    }

    @Test
    void conversionWithOtherPer() {
        assertEquals(3, EmeraldBlocks.blocksToConvert(10, 0, 5, 4)); // 10 missing, 4 per block -> 3
        assertEquals(-1, EmeraldBlocks.blocksToConvert(10, 0, 2, 4));
        assertEquals(0, EmeraldBlocks.blocksToConvert(10, 10, 0, 4));
    }
}
