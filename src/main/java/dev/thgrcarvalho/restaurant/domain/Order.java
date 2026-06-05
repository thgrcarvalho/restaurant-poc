package dev.thgrcarvalho.restaurant.domain;

import java.util.List;
import java.util.Objects;

public record Order(String id, List<String> dishIds) {
    public Order {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(dishIds, "dishIds");
        if (id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (dishIds.isEmpty()) {
            throw new IllegalArgumentException("dishIds must not be empty");
        }
        for (String dishId : dishIds) {
            Objects.requireNonNull(dishId, "dishId");
            if (dishId.isBlank()) {
                throw new IllegalArgumentException("dishId must not be blank");
            }
        }
        dishIds = List.copyOf(dishIds);
    }
}
