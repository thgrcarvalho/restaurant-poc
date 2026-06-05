package dev.thgrcarvalho.restaurant.domain;

import java.time.Duration;
import java.util.Objects;

public record Dish(String id, String name, Station station, Duration prepTime) {
    public Dish {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(station, "station");
        Objects.requireNonNull(prepTime, "prepTime");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (prepTime.isZero() || prepTime.isNegative()) {
            throw new IllegalArgumentException("prepTime must be > 0");
        }
    }
}
