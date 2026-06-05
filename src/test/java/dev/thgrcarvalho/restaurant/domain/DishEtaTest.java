package dev.thgrcarvalho.restaurant.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DishEtaTest {

    private static final Dish BURGER = new Dish("b-1", "Burger", Station.GRILL, Duration.ofMinutes(8));

    @Test
    void totalTimeIsSpanFromPlacedToReady() {
        Instant placed = Instant.parse("2026-06-05T10:00:00Z");
        Instant ready = placed.plus(Duration.ofMinutes(12));
        DishEta eta = new DishEta(BURGER, placed, ready);

        assertEquals(Duration.ofMinutes(12), eta.totalTime());
    }

    @Test
    void waitTimeIsTotalMinusPrepTime() {
        Instant placed = Instant.parse("2026-06-05T10:00:00Z");
        Instant ready = placed.plus(Duration.ofMinutes(12));
        DishEta eta = new DishEta(BURGER, placed, ready);

        assertEquals(Duration.ofMinutes(4), eta.waitTime());
    }

    @Test
    void waitTimeIsZeroForImmediateStart() {
        Instant placed = Instant.parse("2026-06-05T10:00:00Z");
        Instant ready = placed.plus(BURGER.prepTime());
        DishEta eta = new DishEta(BURGER, placed, ready);

        assertEquals(Duration.ZERO, eta.waitTime());
    }

    @Test
    void rejectsReadyBeforePlaced() {
        Instant placed = Instant.parse("2026-06-05T10:00:00Z");
        Instant ready = placed.minusSeconds(1);
        assertThrows(IllegalArgumentException.class, () -> new DishEta(BURGER, placed, ready));
    }
}
