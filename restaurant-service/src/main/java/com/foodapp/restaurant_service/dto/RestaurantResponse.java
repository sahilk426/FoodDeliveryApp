package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.CuisineType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantResponse {

	private Long id;

	private String name;

	private String description;

	private String cuisineType;

	private String city;

	private boolean open;

	private double rating;

	private Double distanceKm;
}
