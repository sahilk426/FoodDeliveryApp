package com.foodapp.restaurant_service.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class ErrorResponse {
	private int status;
	private String message;
	private Instant timestamp;
}
