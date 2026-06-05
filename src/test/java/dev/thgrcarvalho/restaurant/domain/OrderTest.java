package dev.thgrcarvalho.restaurant.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    @Test
    void rejectsEmptyDishList() {
        assertThrows(IllegalArgumentException.class, () -> new Order("o-1", List.of()));
    }

    @Test
    void rejectsBlankId() {
        assertThrows(IllegalArgumentException.class, () -> new Order(" ", List.of("d-1")));
    }

    @Test
    void rejectsBlankDishId() {
        assertThrows(IllegalArgumentException.class, () -> new Order("o-1", List.of(" ")));
    }

    @Test
    void defensivelyCopiesDishIds() {
        List<String> mutable = new ArrayList<>(List.of("d-1"));
        Order order = new Order("o-1", mutable);
        mutable.add("d-2");
        assertEquals(1, order.dishIds().size());
    }
}
