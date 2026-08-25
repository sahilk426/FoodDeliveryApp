package com.foodapp.restaurant_service.repositories;

import com.foodapp.restaurant_service.entities.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

	List<MenuItem> findByRestaurantId(Long restaurantId);

	List<MenuItem> findByRestaurantIdAndAvailableTrue(Long restaurantId);
}
