package dev.thgrcarvalho.restaurant.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StationQueueTest {

    private static final Instant T0 = Instant.parse("2026-06-05T10:00:00Z");

    @Test
    void rejectsZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new StationQueue(Station.GRILL, 0));
    }

    @Test
    void firstDishStartsImmediately() {
        StationQueue queue = new StationQueue(Station.GRILL, 1);
        Instant ready = queue.enqueue(Duration.ofMinutes(5), T0);
        assertEquals(T0.plus(Duration.ofMinutes(5)), ready);
    }

    @Test
    void secondDishWaitsForFirstOnSingleCook() {
        StationQueue queue = new StationQueue(Station.GRILL, 1);
        queue.enqueue(Duration.ofMinutes(5), T0);
        Instant ready = queue.enqueue(Duration.ofMinutes(3), T0);
        assertEquals(T0.plus(Duration.ofMinutes(8)), ready);
    }

    @Test
    void twoDishesRunInParallelOnTwoCooks() {
        StationQueue queue = new StationQueue(Station.GRILL, 2);
        Instant firstReady = queue.enqueue(Duration.ofMinutes(5), T0);
        Instant secondReady = queue.enqueue(Duration.ofMinutes(7), T0);

        assertEquals(T0.plus(Duration.ofMinutes(5)), firstReady);
        assertEquals(T0.plus(Duration.ofMinutes(7)), secondReady);
    }

    @Test
    void thirdDishGoesToCookThatFreesFirst() {
        StationQueue queue = new StationQueue(Station.GRILL, 2);
        queue.enqueue(Duration.ofMinutes(5), T0);
        queue.enqueue(Duration.ofMinutes(7), T0);
        Instant thirdReady = queue.enqueue(Duration.ofMinutes(2), T0);

        assertEquals(T0.plus(Duration.ofMinutes(7)), thirdReady);
    }

    @Test
    void laterPlacedAtSkipsAheadOfFreeCook() {
        StationQueue queue = new StationQueue(Station.GRILL, 1);
        queue.enqueue(Duration.ofMinutes(5), T0);

        Instant placedLater = T0.plus(Duration.ofMinutes(20));
        Instant ready = queue.enqueue(Duration.ofMinutes(3), placedLater);

        assertEquals(placedLater.plus(Duration.ofMinutes(3)), ready);
    }

    @Test
    void rejectsNonPositivePrepTime() {
        StationQueue queue = new StationQueue(Station.GRILL, 1);
        assertThrows(IllegalArgumentException.class, () -> queue.enqueue(Duration.ZERO, T0));
    }

    @Test
    void exposesStationAndCapacity() {
        StationQueue queue = new StationQueue(Station.FRYER, 3);
        assertEquals(Station.FRYER, queue.station());
        assertEquals(3, queue.capacity());
    }
}
