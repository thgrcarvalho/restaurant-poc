package dev.thgrcarvalho.restaurant.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class StationQueue {

    private final Station station;
    private final Instant[] cookBusyUntil;

    public StationQueue(Station station, int capacity) {
        Objects.requireNonNull(station, "station");
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be >= 1");
        }
        this.station = station;
        this.cookBusyUntil = new Instant[capacity];
        for (int i = 0; i < capacity; i++) {
            cookBusyUntil[i] = Instant.MIN;
        }
    }

    public Station station() {
        return station;
    }

    public int capacity() {
        return cookBusyUntil.length;
    }

    public Instant enqueue(Duration prepTime, Instant placedAt) {
        Objects.requireNonNull(prepTime, "prepTime");
        Objects.requireNonNull(placedAt, "placedAt");
        if (prepTime.isZero() || prepTime.isNegative()) {
            throw new IllegalArgumentException("prepTime must be > 0");
        }

        int earliest = 0;
        for (int i = 1; i < cookBusyUntil.length; i++) {
            if (cookBusyUntil[i].isBefore(cookBusyUntil[earliest])) {
                earliest = i;
            }
        }

        Instant start = cookBusyUntil[earliest].isBefore(placedAt) ? placedAt : cookBusyUntil[earliest];
        Instant readyAt = start.plus(prepTime);
        cookBusyUntil[earliest] = readyAt;
        return readyAt;
    }
}
