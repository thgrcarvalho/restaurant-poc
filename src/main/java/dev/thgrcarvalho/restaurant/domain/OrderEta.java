package dev.thgrcarvalho.restaurant.domain;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record OrderEta(Order order, List<DishEta> items) {
    public OrderEta {
        Objects.requireNonNull(order, "order");
        Objects.requireNonNull(items, "items");
        if (items.size() != order.dishIds().size()) {
            throw new IllegalArgumentException(
                "items size " + items.size() + " does not match order size " + order.dishIds().size());
        }
        items = List.copyOf(items);
    }

    public Instant completeAt() {
        return items.stream()
            .map(DishEta::readyAt)
            .max(Comparator.naturalOrder())
            .orElseThrow();
    }
}
