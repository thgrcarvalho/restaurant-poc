package dev.thgrcarvalho.restaurant.infrastructure;

import dev.thgrcarvalho.restaurant.domain.Dish;
import dev.thgrcarvalho.restaurant.domain.MenuRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryMenuRepository implements MenuRepository {

    private final Map<String, Dish> dishes = new HashMap<>();

    public void add(Dish dish) {
        Objects.requireNonNull(dish, "dish");
        dishes.put(dish.id(), dish);
    }

    public void remove(String dishId) {
        Objects.requireNonNull(dishId, "dishId");
        dishes.remove(dishId);
    }

    @Override
    public Optional<Dish> find(String dishId) {
        Objects.requireNonNull(dishId, "dishId");
        return Optional.ofNullable(dishes.get(dishId));
    }
}
