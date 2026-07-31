package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.CuisineType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

@Data
public class UpdateRestaurantRequest {

	private String name;

	private String description;

	private CuisineType cuisineType;

	private String address;

	@DecimalMin("-90.0")
	@DecimalMax("90.0")
	private Double latitude;

	@DecimalMin("-180.0")
	@DecimalMax("180.0")
	private Double longitude;
}
