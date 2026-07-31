package com.foodapp.restaurant_service.repositories;

import com.foodapp.restaurant_service.entities.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantRepository extends JpaRepository<Long, Restaurant> {
	Restaurant findByCity();
}
