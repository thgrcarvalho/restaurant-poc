package dev.thgrcarvalho.restaurant.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DishTest {

    @Test
    void rejectsBlankId() {
        assertThrows(IllegalArgumentException.class,
            () -> new Dish(" ", "Burger", Station.GRILL, Duration.ofMinutes(5)));
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
            () -> new Dish("burger-1", " ", Station.GRILL, Duration.ofMinutes(5)));
    }

    @Test
    void rejectsZeroPrepTime() {
        assertThrows(IllegalArgumentException.class,
            () -> new Dish("burger-1", "Burger", Station.GRILL, Duration.ZERO));
    }

    @Test
    void rejectsNegativePrepTime() {
        assertThrows(IllegalArgumentException.class,
            () -> new Dish("burger-1", "Burger", Station.GRILL, Duration.ofMinutes(-1)));
    }
}
