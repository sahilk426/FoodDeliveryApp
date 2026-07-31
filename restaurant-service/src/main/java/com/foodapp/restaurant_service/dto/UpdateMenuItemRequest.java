package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.ItemCategory;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateMenuItemRequest {

	private String name;

	private String description;

	@Positive
	private BigDecimal price;

	private ItemCategory category;

	private Boolean vegetarian;

	private Boolean available;
}
