package com.foodapp.restaurant_service.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "restaurants")
@Getter
@Setter
@NoArgsConstructor
public class Restaurant {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "name", nullable = false)
	private String name;

	private String description;

	@Enumerated(EnumType.STRING)
	private CuisineType cuisineType;

	private Long ownerId;

	private String addressLine;

	private String city;

	private double latitude;

	private double longitude;

	@Column(name = "is_open")
	private boolean open;

	private double rating;

	@OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<MenuItem> menuItems;
}
