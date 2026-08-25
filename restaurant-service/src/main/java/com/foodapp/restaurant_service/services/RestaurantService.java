package com.foodapp.restaurant_service.services;

import com.foodapp.restaurant_service.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RestaurantService {
	RestaurantResponse createRestaurant(CreateRestaurantRequest request, Long ownerId);
	RestaurantResponse updateRestaurant(Long id, UpdateRestaurantRequest request, Long ownerId);
	RestaurantDetailResponse getRestaurant(Long id);
	Page<RestaurantResponse> listRestaurants(String city, String cuisine, Pageable pageable);
	MenuItemResponse addMenuItem(Long restaurantId, CreateMenuItemRequest request, Long ownerId);
	MenuItemResponse updateMenuItem(Long id, UpdateMenuItemRequest request, Long ownerId);
}
