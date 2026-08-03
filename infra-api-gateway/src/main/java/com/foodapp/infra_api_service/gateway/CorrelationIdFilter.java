package com.foodapp.infra_api_service.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component                            // tells Spring "load this automatically"
@Order(Ordered.HIGHEST_PRECEDENCE)    // run this filter early, before others
public class CorrelationIdFilter implements GlobalFilter {

	private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);
	private static final String HEADER = "X-Correlation-Id";

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		// 1. Look for an existing correlation id on the incoming request
		String correlationId = exchange.getRequest().getHeaders().getFirst(HEADER);

		// 2. If there isn't one, make a fresh random id
		if (correlationId == null || correlationId.isBlank()) {
			correlationId = UUID.randomUUID().toString();
		}

		// 3. Attach it to the request so it travels downstream to the services
		final String id = correlationId;
		ServerHttpRequest mutated = exchange.getRequest().mutate()
				.header(HEADER, id)
				.build();

		// echo it back to the caller too
		exchange.getResponse().getHeaders().set(HEADER, id);

		// 4. Log what came in, with its id
		log.info("Incoming request: {} {}  [correlationId={}]",
				exchange.getRequest().getMethod(),
				exchange.getRequest().getURI().getPath(),
				id);

		// 5. Let the request continue on its way
		return chain.filter(exchange.mutate().request(mutated).build());
	}
}
