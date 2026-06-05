package dev.thgrcarvalho.restaurant.infrastructure;

import dev.thgrcarvalho.restaurant.domain.Dish;
import dev.thgrcarvalho.restaurant.domain.Station;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryMenuRepositoryTest {

    private static final Dish BURGER = new Dish("burger-1", "Burger", Station.GRILL, Duration.ofMinutes(8));

    @Test
    void returnsEmptyForUnknownDish() {
        InMemoryMenuRepository repo = new InMemoryMenuRepository();
        assertTrue(repo.find("missing").isEmpty());
    }

    @Test
    void returnsAddedDish() {
        InMemoryMenuRepository repo = new InMemoryMenuRepository();
        repo.add(BURGER);
        assertEquals(BURGER, repo.find("burger-1").orElseThrow());
    }

    @Test
    void overwritesExistingDishWithSameId() {
        InMemoryMenuRepository repo = new InMemoryMenuRepository();
        repo.add(BURGER);
        Dish updated = new Dish("burger-1", "Burger Deluxe", Station.GRILL, Duration.ofMinutes(10));
        repo.add(updated);

        assertEquals(updated, repo.find("burger-1").orElseThrow());
    }

    @Test
    void removeDeletesEntry() {
        InMemoryMenuRepository repo = new InMemoryMenuRepository();
        repo.add(BURGER);
        repo.remove("burger-1");
        assertTrue(repo.find("burger-1").isEmpty());
    }
}
