package cc.cassian.trading;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FavoriteTradesTest {

    @Test
    void keyIsStableAndDistinguishesParts() {
        assertEquals(FavoriteTrades.key("a", null, "b"), FavoriteTrades.key("a", "", "b"));
        assertNotEquals(FavoriteTrades.key("a", "b", "c"), FavoriteTrades.key("a", "c", "b"));
    }

    @Test
    void toggleAddsThenRemoves() {
        List<String> favs = new ArrayList<>();
        assertTrue(FavoriteTrades.toggle(favs, "k"));
        assertEquals(List.of("k"), favs);
        assertFalse(FavoriteTrades.toggle(favs, "k"));
        assertTrue(favs.isEmpty());
    }

    @Test
    void matchesReturnsOfferIndexesInOrder() {
        List<String> favs = List.of("b", "d");
        assertEquals(List.of(1, 3), FavoriteTrades.matches(favs, List.of("a", "b", "c", "d")));
        assertTrue(FavoriteTrades.matches(favs, List.of("x")).isEmpty());
        assertTrue(FavoriteTrades.matches(List.of(), List.of("a")).isEmpty());
    }
}
