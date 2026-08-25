package com.foodapp.restaurant_service.mapper;

import com.foodapp.restaurant_service.dto.MenuItemResponse;
import com.foodapp.restaurant_service.dto.RestaurantDetailResponse;
import com.foodapp.restaurant_service.dto.RestaurantResponse;
import com.foodapp.restaurant_service.entities.MenuItem;
import com.foodapp.restaurant_service.entities.Restaurant;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RestaurantMapper {

	// one dish → its box
	public MenuItemResponse toMenuItemResponse(MenuItem item) {
		return MenuItemResponse.builder()
				       .id(item.getId())
				       .name(item.getName())
				       .description(item.getDescription())
				       .price(item.getPrice())
				       .category(item.getCategory())
				       .available(item.getAvailable())
				       .vegetarian(item.getVegetarian())
				       .build();
	}

	// restaurant → short box (for lists)
	public RestaurantResponse toRestaurantResponse(Restaurant r) {
		return RestaurantResponse.builder()
				       .id(r.getId())
				       .name(r.getName())
				       .description(r.getDescription())
				       .cuisineType(r.getCuisineType())
				       .city(r.getCity())
				       .open(r.isOpen())
				       .rating(r.getRating())
				       .build();
	}

	// restaurant → long box (with the menu)
	public RestaurantDetailResponse toDetailResponse(Restaurant r) {

		List<MenuItemResponse> items = (r.getMenuItems() == null)
				                               ? List.of()
				                               : r.getMenuItems().stream()
						                                 .map(this::toMenuItemResponse)     // convert each dish
						                                 .collect(Collectors.toList());

		return RestaurantDetailResponse.builder()
				       .id(r.getId())
				       .name(r.getName())
				       .description(r.getDescription())
				       .cuisineType(r.getCuisineType())
				       .addressLine(r.getAddressLine())
				       .city(r.getCity())
				       .latitude(r.getLatitude())
				       .longitude(r.getLongitude())
				       .open(r.isOpen())
				       .rating(r.getRating())
				       .menuItems(items)
				       .build();
	}
}