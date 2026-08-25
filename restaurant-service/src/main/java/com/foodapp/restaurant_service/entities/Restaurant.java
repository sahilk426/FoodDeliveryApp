package com.foodapp.restaurant_service.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Restaurant {


	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(length = 1000)
	private String description;

	@Column(name = "cuisine_type")
	private String cuisineType;              // e.g. INDIAN, CHINESE

	@Column(name = "owner_id", nullable = false)
	private Long ownerId;                    // just a number! user lives in auth-service

	@Column(name = "address_line")
	private String addressLine;

	private String city;

	private Double latitude;                 // map position
	private Double longitude;

	private boolean open = true;             // taking orders right now?

	private Double rating = 0.0;

	// 👇 one restaurant has MANY menu items
	@OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<MenuItem> menuItems = new ArrayList<>();
}
