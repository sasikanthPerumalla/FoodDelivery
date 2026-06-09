package com.fooddelivery.app.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.fooddelivery.app.entity.Restaurant;
import com.fooddelivery.app.service.RestaurantService;

@RestController
@RequestMapping("api/restaurant")
@CrossOrigin(origins = "http://localhost:1234")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping(path = "/bulk-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<Restaurant>> uploadRestaurants(@RequestPart("file") MultipartFile file) {
        try {
            List<Restaurant> savedRestaurants = restaurantService.saveRestaurantsFromFile(file);
            return ResponseEntity.ok(savedRestaurants);
        } catch (IllegalArgumentException | IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

}
