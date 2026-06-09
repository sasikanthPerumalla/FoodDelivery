package com.fooddelivery.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.fooddelivery.app.entity.RestaurantMenu;

@Repository
public interface RestaurantMenuRepository extends JpaRepository<RestaurantMenu, Long> {

    @Query("select rm from RestaurantMenu rm where rm.restaurant.id = :restaurantId order by rm.id")
    Optional<List<RestaurantMenu>> findByRestaurantId(Long restaurantId);
}
