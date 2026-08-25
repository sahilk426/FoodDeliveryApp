package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.ItemCategory;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMenuItemRequest {

	private String name;

	private String description;

	@Positive
	private BigDecimal price;

	private ItemCategory category;

	private Boolean vegetarian;

	private Boolean available;
}
