package com.fooddelivery.app.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    public List<Restaurant> saveRestaurantsFromFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty.");
        }

        try (InputStream inputStream = file.getInputStream(); Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);
            List<Restaurant> restaurants = new ArrayList<>();
            DataFormatter formatter = new DataFormatter();
            boolean firstRow = true;

            for (Row row : sheet) {
                if (isRowEmpty(row, formatter)) {
                    continue;
                }

                if (firstRow && isHeader(row, formatter)) {
                    firstRow = false;
                    continue;
                }
                firstRow = false;

                String[] values = parseXlsxRow(row, formatter);
                if (values.length < 10) {
                    throw new IllegalArgumentException(
                            "Restaurant upload file must contain 10 columns: name,imageId,description,address,phoneNumber,email,openingHours,costForTwo,rating,cuisineType");
                }

                restaurants.add(buildRestaurant(values));
            }

            if (restaurants.isEmpty()) {
                throw new IllegalArgumentException("Uploaded file does not contain any restaurant records.");
            }

            return restaurantRepository.saveAll(restaurants);
        }
    }

    private static boolean isHeader(Row row, DataFormatter formatter) {
        if (row == null) {
            return false;
        }
        String firstCell = formatter.formatCellValue(row.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK))
                .toLowerCase().trim();
        return firstCell.contains("name") || firstCell.contains("restaurant");
    }

    private static boolean isRowEmpty(Row row, DataFormatter formatter) {
        if (row == null) {
            return true;
        }

        for (int i = 0; i < 10; i++) {
            Cell cell = row.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
            if (cell != null && !formatter.formatCellValue(cell).isBlank()) {
                return false;
            }
        }

        return true;
    }

    private static String[] parseXlsxRow(Row row, DataFormatter formatter) {
        String[] values = new String[10];
        for (int i = 0; i < 10; i++) {
            Cell cell = row.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            values[i] = formatter.formatCellValue(cell).trim();
        }
        return values;
    }

    private static Restaurant buildRestaurant(String[] values) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(values[0]);
        restaurant.setImageId(values[1]);
        restaurant.setDescription(values[2]);
        restaurant.setAddress(values[3]);
        restaurant.setPhoneNumber(values[4]);
        restaurant.setEmail(values[5]);
        restaurant.setOpeningHours(values[6]);
        restaurant.setCostForTwo(values[7]);
        restaurant.setRating(values[8]);
        restaurant.setCuisineType(values[9]);
        return restaurant;
    }

}
