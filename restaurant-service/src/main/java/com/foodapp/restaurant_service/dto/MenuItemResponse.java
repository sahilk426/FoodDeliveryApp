package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.ItemCategory;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class MenuItemResponse {

	private Long id;

	private String name;

	private String description;

	private BigDecimal price;

	private ItemCategory category;

	private Boolean available;

	private Boolean vegetarian;
}
