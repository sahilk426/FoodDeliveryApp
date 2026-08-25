package com.foodapp.restaurant_service.services.impl;

import com.foodapp.restaurant_service.dto.*;
import com.foodapp.restaurant_service.entities.MenuItem;
import com.foodapp.restaurant_service.entities.Restaurant;
import com.foodapp.restaurant_service.exception.ForbiddenException;
import com.foodapp.restaurant_service.exception.ResourceNotFoundException;
import com.foodapp.restaurant_service.mapper.RestaurantMapper;
import com.foodapp.restaurant_service.repositories.MenuItemRepository;
import com.foodapp.restaurant_service.repositories.RestaurantRepository;
import com.foodapp.restaurant_service.services.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

	private final MenuItemRepository menuItemRepository;
	private final RestaurantRepository restaurantRepository;
	private final RestaurantMapper restaurantMapper;

	@Override
	@Transactional
	public RestaurantResponse createRestaurant(CreateRestaurantRequest request, Long ownerId) {
		Restaurant toSaveRestaurant = Restaurant.builder()
				                              .name(request.getName())
				                              .description(request.getDescription())
				                              .cuisineType(request.getCuisineType())
				                              .ownerId(ownerId)
				                              .addressLine(request.getAddress())
				                              .city(request.getCity())
				                              .latitude(request.getLatitude())
				                              .longitude(request.getLongitude())
				                              .build();
		Restaurant saved = restaurantRepository.save(toSaveRestaurant);
		return restaurantMapper.toRestaurantResponse(saved);
	}

	@Override
	public RestaurantResponse updateRestaurant(Long id, UpdateRestaurantRequest request, Long ownerId) {
		Restaurant restaurant = restaurantRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("user with id, " + id + " not found"));
		checkOwner(restaurant, ownerId);                // 🔒 THE OWNER CHECK

		// only change what was actually provided (null = leave alone)
		if (request.getName() != null)        restaurant.setName(request.getName());
		if (request.getDescription() != null) restaurant.setDescription(request.getDescription());
		if (request.getCuisineType() != null) restaurant.setCuisineType(request.getCuisineType());
		if (request.getAddress() != null) restaurant.setAddressLine(request.getAddress());
		if (request.getCity() != null)        restaurant.setCity(request.getCity());
		if (request.getLatitude() != null)    restaurant.setLatitude(request.getLatitude());
		if (request.getLongitude() != null)   restaurant.setLongitude(request.getLongitude());
		if (request.getOpen() != null)        restaurant.setOpen(request.getOpen());

		Restaurant saved = restaurantRepository.save(restaurant);
		return restaurantMapper.toRestaurantResponse(saved);
	}

	@Override
	public RestaurantDetailResponse getRestaurant(Long id) {
		Restaurant restaurant = restaurantRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User Not Found with id " + id));
		return restaurantMapper.toDetailResponse(restaurant);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<RestaurantResponse> listRestaurants(String city, String cuisine, Pageable pageable) {
		Page<Restaurant> found;

		if (city != null && !city.isBlank()) {
			found = restaurantRepository.findByCity(city, pageable);
		} else if (cuisine != null && !cuisine.isBlank()) {
			found = restaurantRepository.findByCuisineType(cuisine, pageable);
		} else {
			found = restaurantRepository.findAll(pageable);
		}

		return found.map(restaurantMapper::toRestaurantResponse);
	}

	@Override
	public MenuItemResponse addMenuItem(Long restaurantId, CreateMenuItemRequest request, Long ownerId) {
		Restaurant restaurant = restaurantRepository.findById(restaurantId).orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
		checkOwner(restaurant, ownerId);
		MenuItem item = MenuItem.builder()
				                .restaurant(restaurant)
				                .name(request.getName())
				                .description(request.getDescription())
				                .price(request.getPrice())
				                .category(request.getCategory())
				                .available(true)
				                .vegetarian(request.getVegetarian())
				                .build();
		MenuItem saved = menuItemRepository.save(item);
		return restaurantMapper.toMenuItemResponse(saved);
	}

	@Override
	public MenuItemResponse updateMenuItem(Long id, UpdateMenuItemRequest request, Long ownerId) {
		MenuItem item = menuItemRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
		checkOwner(item.getRestaurant(), ownerId);
		if (request.getName() != null) item.setName(request.getName());
		if (request.getDescription() != null) item.setDescription(request.getDescription());
		if (request.getPrice() != null) item.setPrice(request.getPrice());
		if (request.getCategory() != null) item.setCategory(request.getCategory());
		if (request.getVegetarian() != null) item.setVegetarian(request.getVegetarian());
		MenuItem saved = menuItemRepository.save(item);
		return restaurantMapper.toMenuItemResponse(saved);
	}

	private void checkOwner(Restaurant restaurant, Long userId) {
		if (!restaurant.getOwnerId().equals(userId)) {
			throw new ForbiddenException("You do not own this restaurant");
		}
	}
}
