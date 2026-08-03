package com.foodapp.infra_api_service.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;

@Configuration
public class RateLimiterConfig {

	@Bean
	public KeyResolver ipKeyResolver() {
		// count requests per client IP address
		return exchange -> {
			InetSocketAddress addr = exchange.getRequest().getRemoteAddress();
			String ip = (addr != null) ? addr.getAddress().getHostAddress() : "unknown";
			return Mono.just(ip);
		};
	}
}