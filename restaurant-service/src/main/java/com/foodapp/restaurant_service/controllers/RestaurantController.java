package com.foodapp.restaurant_service.controllers;

import com.foodapp.restaurant_service.dto.*;
import com.foodapp.restaurant_service.security.CurrentUser;
import com.foodapp.restaurant_service.services.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurants", description = "Browse restaurants and manage your own")
public class RestaurantController {

	private final RestaurantService restaurantService;

	// ---------- CREATE a restaurant (OWNER only) 🔒 ----------
	@Operation(summary = "Create a new restaurant (owner only)")
	@PreAuthorize("hasRole('RESTAURANT_OWNER')")
	@PostMapping
	public ResponseEntity<RestaurantResponse> create(
			@Valid @RequestBody CreateRestaurantRequest request,
			Authentication authentication) {

		Long ownerId = CurrentUser.id(authentication);        // 🎟️ from the token
		RestaurantResponse response = restaurantService.createRestaurant(request, ownerId);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);   // 201
	}

	// ---------- UPDATE a restaurant (OWNER only + must be yours) 🔒 ----------
	@Operation(summary = "Update your restaurant")
	@PreAuthorize("hasRole('RESTAURANT_OWNER')")
	@PutMapping("/{id}")
	public ResponseEntity<RestaurantResponse> update(
			@PathVariable Long id,
			@Valid @RequestBody UpdateRestaurantRequest request,
			Authentication authentication) {

		Long ownerId = CurrentUser.id(authentication);
		return ResponseEntity.ok(restaurantService.updateRestaurant(id, request, ownerId));  // 200
	}

	// ---------- GET one restaurant (public) 🍕 ----------
	@Operation(summary = "Get one restaurant with its full menu")
	@GetMapping("/{id}")
	public ResponseEntity<RestaurantDetailResponse> getOne(@PathVariable Long id) {
		return ResponseEntity.ok(restaurantService.getRestaurant(id));     // 200
	}

	// ---------- LIST restaurants, paged + filtered (public) 📄 ----------
	@Operation(summary = "Browse restaurants (paged, optional city/cuisine filter)")
	@GetMapping
	public ResponseEntity<Page<RestaurantResponse>> list(
			@RequestParam(required = false) String city,
			@RequestParam(required = false) String cuisine,
			Pageable pageable) {

		return ResponseEntity.ok(restaurantService.listRestaurants(city, cuisine, pageable));
	}

	// ---------- ADD a dish (OWNER only) 🍔 ----------
	@Operation(summary = "Add a menu item to your restaurant")
	@PreAuthorize("hasRole('RESTAURANT_OWNER')")
	@PostMapping("/{id}/items")
	public ResponseEntity<MenuItemResponse> addItem(
			@PathVariable Long id,
			@Valid @RequestBody CreateMenuItemRequest request,
			Authentication authentication) {

		Long ownerId = CurrentUser.id(authentication);
		MenuItemResponse response = restaurantService.addMenuItem(id, request, ownerId);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);   // 201
	}

	// ---------- UPDATE a dish (OWNER only) 🍔 ----------
	@Operation(summary = "Update a menu item (price, availability, ...)")
	@PreAuthorize("hasRole('RESTAURANT_OWNER')")
	@PutMapping("/items/{itemId}")
	public ResponseEntity<MenuItemResponse> updateItem(
			@PathVariable Long itemId,
			@Valid @RequestBody UpdateMenuItemRequest request,
			Authentication authentication) {

		Long ownerId = CurrentUser.id(authentication);
		return ResponseEntity.ok(restaurantService.updateMenuItem(itemId, request, ownerId));
	}
}
