package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.CuisineType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRestaurantRequest {

	@NotBlank
	private String name;

	private String description;

	private String cuisineType;

	private String address;

	private String city;

	@NotNull
	@DecimalMin("-90.0")
	@DecimalMax("90.0")
	private Double latitude;

	@NotNull
	@DecimalMin("-180.0")
	@DecimalMax("180.0")
	private Double longitude;
}
