package dev.thgrcarvalho.restaurant.application;

import dev.thgrcarvalho.restaurant.domain.Dish;
import dev.thgrcarvalho.restaurant.domain.DishEta;
import dev.thgrcarvalho.restaurant.domain.DishNotFoundException;
import dev.thgrcarvalho.restaurant.domain.Order;
import dev.thgrcarvalho.restaurant.domain.OrderEta;
import dev.thgrcarvalho.restaurant.domain.Station;
import dev.thgrcarvalho.restaurant.infrastructure.InMemoryMenuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KitchenTest {

    private static final Instant T0 = Instant.parse("2026-06-05T10:00:00Z");
    private static final Dish BURGER = new Dish("burger-1", "Cheeseburger", Station.GRILL, Duration.ofMinutes(8));
    private static final Dish STEAK  = new Dish("steak-1",  "Ribeye",       Station.GRILL, Duration.ofMinutes(12));
    private static final Dish FRIES  = new Dish("fries-1",  "Fries",        Station.FRYER, Duration.ofMinutes(5));
    private static final Dish SALAD  = new Dish("salad-1",  "Caesar",       Station.SALAD, Duration.ofMinutes(4));

    private InMemoryMenuRepository menu;

    @BeforeEach
    void seedMenu() {
        menu = new InMemoryMenuRepository();
        menu.add(BURGER);
        menu.add(STEAK);
        menu.add(FRIES);
        menu.add(SALAD);
    }

    @Test
    void singleDishOrderReadyAfterPrepTime() {
        Kitchen kitchen = new Kitchen(menu, Map.of());
        OrderEta eta = kitchen.place(new Order("o-1", List.of("burger-1")), T0);

        assertEquals(1, eta.items().size());
        assertEquals(T0.plus(Duration.ofMinutes(8)), eta.items().get(0).readyAt());
        assertEquals(Duration.ZERO, eta.items().get(0).waitTime());
    }

    @Test
    void parallelStationsRunIndependently() {
        Kitchen kitchen = new Kitchen(menu, Map.of());
        OrderEta eta = kitchen.place(
            new Order("o-1", List.of("burger-1", "fries-1", "salad-1")), T0);

        assertEquals(T0.plus(Duration.ofMinutes(8)), eta.items().get(0).readyAt());
        assertEquals(T0.plus(Duration.ofMinutes(5)), eta.items().get(1).readyAt());
        assertEquals(T0.plus(Duration.ofMinutes(4)), eta.items().get(2).readyAt());
        assertEquals(T0.plus(Duration.ofMinutes(8)), eta.completeAt());
    }

    @Test
    void sameStationBacklogStacks() {
        Kitchen kitchen = new Kitchen(menu, Map.of());
        OrderEta eta = kitchen.place(
            new Order("o-1", List.of("burger-1", "steak-1")), T0);

        assertEquals(T0.plus(Duration.ofMinutes(8)), eta.items().get(0).readyAt());
        assertEquals(T0.plus(Duration.ofMinutes(20)), eta.items().get(1).readyAt());
        assertEquals(Duration.ofMinutes(8), eta.items().get(1).waitTime());
    }

    @Test
    void capacityHonoredAcrossOrders() {
        Kitchen kitchen = new Kitchen(menu, Map.of(Station.GRILL, 2));
        OrderEta first = kitchen.place(new Order("o-1", List.of("burger-1", "steak-1")), T0);
        OrderEta second = kitchen.place(new Order("o-2", List.of("burger-1")), T0);

        assertEquals(T0.plus(Duration.ofMinutes(8)), first.items().get(0).readyAt());
        assertEquals(T0.plus(Duration.ofMinutes(12)), first.items().get(1).readyAt());
        assertEquals(T0.plus(Duration.ofMinutes(16)), second.items().get(0).readyAt());
    }

    @Test
    void laterOrderUsesFreshTimelineWhenAllCooksAreFree() {
        Kitchen kitchen = new Kitchen(menu, Map.of());
        kitchen.place(new Order("o-1", List.of("burger-1")), T0);

        Instant later = T0.plus(Duration.ofMinutes(30));
        OrderEta eta = kitchen.place(new Order("o-2", List.of("burger-1")), later);

        assertEquals(later.plus(Duration.ofMinutes(8)), eta.items().get(0).readyAt());
        assertEquals(Duration.ZERO, eta.items().get(0).waitTime());
    }

    @Test
    void unknownDishThrows() {
        Kitchen kitchen = new Kitchen(menu, Map.of());
        Order order = new Order("o-1", List.of("ghost-dish"));
        assertThrows(DishNotFoundException.class, () -> kitchen.place(order, T0));
    }

    @Test
    void totalAndWaitTimesAreConsistent() {
        Kitchen kitchen = new Kitchen(menu, Map.of());
        OrderEta eta = kitchen.place(
            new Order("o-1", List.of("burger-1", "steak-1")), T0);

        for (DishEta item : eta.items()) {
            assertEquals(item.totalTime(), item.waitTime().plus(item.dish().prepTime()));
        }
    }
}
