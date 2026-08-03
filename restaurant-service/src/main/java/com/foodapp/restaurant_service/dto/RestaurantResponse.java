package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.CuisineType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RestaurantResponse {

	private Long id;

	private String name;

	private String description;

	private CuisineType cuisineType;

	private String city;

	private boolean open;

	private double rating;

	private Double distanceKm;
}
