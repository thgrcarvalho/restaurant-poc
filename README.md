# restaurant-poc

OOAD exercise: a kitchen queue system that tells you **when each dish in an order will be ready**, accounting for which station prepares it and how many cooks are working that station.

Pure Java 21 + JUnit 5. No external dependencies.

## Caller API

```java
InMemoryMenuRepository menu = new InMemoryMenuRepository();
menu.add(new Dish("burger-1", "Cheeseburger", Station.GRILL,  Duration.ofMinutes(8)));
menu.add(new Dish("fries-1",  "Fries",        Station.FRYER,  Duration.ofMinutes(5)));
menu.add(new Dish("salad-1",  "Caesar",       Station.SALAD,  Duration.ofMinutes(4)));

Kitchen kitchen = new Kitchen(menu, Map.of(Station.GRILL, 2));    // 2 cooks at the grill

OrderEta eta = kitchen.place(
    new Order("o-1", List.of("burger-1", "fries-1", "salad-1")),
    Instant.now());

eta.items().forEach(item ->
    System.out.printf("%s ready at %s (wait: %s)%n",
        item.dish().name(), item.readyAt(), item.waitTime()));
System.out.println("Whole order done at: " + eta.completeAt());
```

## Design

DDD-flavoured layered packaging. Dependencies point inward: `infrastructure → domain`, `application → domain`, `domain →` nothing.

```
dev.thgrcarvalho.restaurant
├── domain/                          ← types, contracts, scheduling rule
│   ├── Station                      (enum: GRILL, FRYER, SALAD, PASTA, DESSERT, DRINK)
│   ├── Dish                         (id, name, station, prepTime)
│   ├── Order                        (id, dishIds)
│   ├── DishEta, OrderEta            (output value records — derive totalTime/waitTime/completeAt)
│   ├── StationQueue                 (per-station scheduler — N cook timelines, greedy assignment)
│   ├── MenuRepository               (port)
│   └── DishNotFoundException
├── application/
│   └── Kitchen                      (orchestrates: menu lookup → station dispatch → ETA)
└── infrastructure/
    └── InMemoryMenuRepository       (adapter)
```

### The scheduling rule (the OOAD core)

Each `StationQueue` holds `N` cook timelines — one `Instant` per cook recording "this cook is busy until X." When a dish arrives:

1. Pick the cook with the **earliest `busyUntil`** (greedy).
2. The dish starts at `max(cook.busyUntil, placedAt)` — a free cook starts immediately, a busy one finishes their current dish first.
3. The dish is ready at `start + prepTime`.
4. Update that cook's timeline.

That single rule covers all the interesting cases:

- **Empty kitchen** → dish starts at `placedAt`.
- **Single cook with a backlog** → dish stacks behind the queue.
- **Multiple cooks free** → dish takes any of them; the others stay free.
- **Multiple cooks busy** → dish goes to whoever frees first.
- **Order placed long after the last one** → all cooks are "in the past" → dish starts at `placedAt`.

The timeline is a **forward projection** — past `busyUntil` values are harmless because they're always less than `placedAt`.

### Why per-station capacity, not per-cook objects

Cooks are interchangeable within a station. Modelling them as `int capacity` + an `Instant[]` of busy-until times is enough to express "this many parallel slots." Adding a `Cook` class with names, schedules, breaks, etc. would be a YAGNI escalation — the exercise only needs the queueing math.

### Why `MenuRepository` is a port

Same shape as `TariffRepository` in `logistic-poc`: domain defines the contract (`Optional<Dish> find(String)`), application depends on the interface, infrastructure provides the in-memory adapter. Swap for `JdbcMenuRepository` later — `Kitchen` doesn't care.

### Why `placedAt` is a parameter, not a `Clock`

The interesting test scenarios all parameterize *when* the order arrives ("now," "30 minutes after the previous order"). An explicit `Instant placedAt` parameter expresses that intent more directly than wiring a mutable test clock through the constructor.

### What's deliberately NOT modelled

- **Cancellation / completion** — once enqueued, dishes stay on the timeline. The system is predictive, not stateful for execution.
- **Multi-station dishes** — a dish belongs to one station (no "grill the patty, fry the bun" routing).
- **Priority / VIP orders** — strict FIFO inside each cook.
- **Thread safety** — single-threaded callers assumed. Add `synchronized` on `Kitchen.place(...)` if you need concurrent intake.

Each of these would be a clean extension: cancellation = remove from a cook's timeline; multi-station = a dish has a `List<StationStep>` and ETA chains them; priority = use a `PriorityQueue` keyed by priority + arrival.

## Build & test

```bash
./gradlew test
```

Requires JDK 21.

## Source

OOAD Challenges Round 1 — item 5, from [diegopacheco.github.io/tech-resources/java-resources.html](https://diegopacheco.github.io/tech-resources/java-resources.html).
