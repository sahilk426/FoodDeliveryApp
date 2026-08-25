package com.foodapp.restaurant_service.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "menu_items")
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class MenuItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "restaurant_id", nullable = false) //don't fetch the whole restaurant from the database
	// unless I actually ask for it."
	// This keeps things fast (EAGER would always fetch it, even when you don't need it).
	private Restaurant restaurant;
	@Column(name = "name", nullable = false)
	private String name;
	@Column(length = 1000)
	private String description;

	// 💰 MONEY: BigDecimal, never double!
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;
	@Enumerated(EnumType.STRING)
	private ItemCategory category;
	private Boolean available = true;
	private Boolean vegetarian = false;
}
