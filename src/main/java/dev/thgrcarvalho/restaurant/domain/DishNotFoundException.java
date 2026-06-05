package dev.thgrcarvalho.restaurant.domain;

public class DishNotFoundException extends RuntimeException {
    public DishNotFoundException(String dishId) {
        super("no dish found with id " + dishId);
    }
}
