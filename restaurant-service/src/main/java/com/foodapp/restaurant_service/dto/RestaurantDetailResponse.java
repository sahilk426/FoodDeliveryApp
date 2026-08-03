package com.foodapp.restaurant_service.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class RestaurantDetailResponse extends RestaurantResponse {

	private List<MenuItemResponse> menuItems;
}
