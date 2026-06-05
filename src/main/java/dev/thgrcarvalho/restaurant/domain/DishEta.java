package dev.thgrcarvalho.restaurant.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record DishEta(Dish dish, Instant placedAt, Instant readyAt) {
    public DishEta {
        Objects.requireNonNull(dish, "dish");
        Objects.requireNonNull(placedAt, "placedAt");
        Objects.requireNonNull(readyAt, "readyAt");
        if (readyAt.isBefore(placedAt)) {
            throw new IllegalArgumentException("readyAt must not be before placedAt");
        }
    }

    public Duration totalTime() {
        return Duration.between(placedAt, readyAt);
    }

    public Duration waitTime() {
        return totalTime().minus(dish.prepTime());
    }
}
