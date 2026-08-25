package com.foodapp.restaurant_service.dto;

import com.foodapp.restaurant_service.entities.ItemCategory;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemResponse {

	private Long id;

	private String name;

	private String description;

	private BigDecimal price;

	private ItemCategory category;

	private Boolean available;

	private Boolean vegetarian;
}
