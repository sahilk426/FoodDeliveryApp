package com.foodapp.restaurant_service.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "menuitem")
@Getter
@Setter
@NoArgsConstructor
public class MenuItem {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne
	private Restaurant restaurant;
	@Column(name = "name", nullable = false)
	private String name;
	private String description;
	private BigDecimal price;
	private ItemCategory category;
	private Boolean available;
	private Boolean vegetarian;
}
