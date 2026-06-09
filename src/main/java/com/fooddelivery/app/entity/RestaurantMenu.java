package com.fooddelivery.app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "restaurant_menu")
public class RestaurantMenu {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @ManyToOne
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    private String itemName;

    private String description;

    private String imageId;

    private String category;

    private String availability;

    private String rating;

    private String calories;

    private String preparationTime;

    private String spiceLevel;

    private String dietaryPreferences;

    private String portionSize;

    private String ingredients;

    private String price;

}
