package dev.thgrcarvalho.restaurant.domain;

import java.util.Optional;

public interface MenuRepository {
    Optional<Dish> find(String dishId);
}
