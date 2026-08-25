package com.foodapp.restaurant_service.repositories;

import com.foodapp.restaurant_service.entities.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
	List<Restaurant> findByCity(String city);
	Page<Restaurant> findByCuisineType(String cuisineType, Pageable pageable);
	List<Restaurant> findByOwnerId(Long ownerId);
	Page<Restaurant> findByCity(String city, Pageable pageable);
}
