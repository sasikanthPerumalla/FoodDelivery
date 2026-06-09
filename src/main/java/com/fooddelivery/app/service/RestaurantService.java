package com.fooddelivery.app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fooddelivery.app.Exception.RestaurantNotFoundException;
import com.fooddelivery.app.entity.Restaurant;
import com.fooddelivery.app.entity.RestaurantMenu;
import com.fooddelivery.app.repository.RestaurantMenuRepository;
import com.fooddelivery.app.repository.RestaurantRepository;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    private final RestaurantMenuRepository restaurantMenuRepository;

    public RestaurantService(RestaurantRepository restaurantRepository,
            RestaurantMenuRepository restaurantMenuRepository) {
        this.restaurantRepository = restaurantRepository;
        this.restaurantMenuRepository = restaurantMenuRepository;
    }

    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    public Restaurant getRestaurantById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurant not found with id: " + id));
    }

    public Restaurant createRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public Restaurant updateRestaurant(Long id, Restaurant restaurantDetails) {
        Restaurant restaurant = getRestaurantById(id);
        restaurant.setName(restaurantDetails.getName());
        restaurant.setAddress(restaurantDetails.getAddress());
        restaurant.setPhoneNumber(restaurantDetails.getPhoneNumber());
        return restaurantRepository.save(restaurant);
    }

    public List<RestaurantMenu> retrieveRestaurantMenu(Long restaurantId) {
        return restaurantMenuRepository.findByRestaurantId(restaurantId).orElseThrow(
                () -> new RestaurantNotFoundException("Menu not found for restaurant id: " + restaurantId));
    }

    public void updateRestaurantMenu(Long restaurantId, List<RestaurantMenu> menuItems) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        for (RestaurantMenu menuItem : menuItems) {
            menuItem.setRestaurant(restaurant);
            restaurantMenuRepository.save(menuItem);
        }
    }

}
