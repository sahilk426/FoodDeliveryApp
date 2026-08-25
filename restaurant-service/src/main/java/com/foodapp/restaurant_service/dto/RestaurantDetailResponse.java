package com.foodapp.restaurant_service.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantDetailResponse {

	private Long id;
	private String name;
	private String description;
	private String cuisineType;
	private String addressLine;
	private String city;
	private Double latitude;
	private Double longitude;
	private boolean open;
	private Double rating;
	private List<MenuItemResponse> menuItems;
}
