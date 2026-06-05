package dev.thgrcarvalho.restaurant.application;

import dev.thgrcarvalho.restaurant.domain.Dish;
import dev.thgrcarvalho.restaurant.domain.DishEta;
import dev.thgrcarvalho.restaurant.domain.DishNotFoundException;
import dev.thgrcarvalho.restaurant.domain.MenuRepository;
import dev.thgrcarvalho.restaurant.domain.Order;
import dev.thgrcarvalho.restaurant.domain.OrderEta;
import dev.thgrcarvalho.restaurant.domain.Station;
import dev.thgrcarvalho.restaurant.domain.StationQueue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class Kitchen {

    private final MenuRepository menu;
    private final Map<Station, StationQueue> queues;

    public Kitchen(MenuRepository menu, Map<Station, Integer> capacities) {
        this.menu = Objects.requireNonNull(menu, "menu");
        Objects.requireNonNull(capacities, "capacities");
        Map<Station, StationQueue> built = new EnumMap<>(Station.class);
        for (Station station : Station.values()) {
            int capacity = capacities.getOrDefault(station, 1);
            built.put(station, new StationQueue(station, capacity));
        }
        this.queues = built;
    }

    public OrderEta place(Order order, Instant placedAt) {
        Objects.requireNonNull(order, "order");
        Objects.requireNonNull(placedAt, "placedAt");

        List<DishEta> etas = new ArrayList<>(order.dishIds().size());
        for (String dishId : order.dishIds()) {
            Dish dish = menu.find(dishId).orElseThrow(() -> new DishNotFoundException(dishId));
            StationQueue queue = queues.get(dish.station());
            Instant readyAt = queue.enqueue(dish.prepTime(), placedAt);
            etas.add(new DishEta(dish, placedAt, readyAt));
        }
        return new OrderEta(order, etas);
    }
}
