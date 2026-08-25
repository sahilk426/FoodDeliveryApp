package com.foodapp.infra_api_service.gateway;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Order(0)
public class IdentityForwardFilter implements GlobalFilter {

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		return ReactiveSecurityContextHolder.getContext()
				       .map(ctx -> ctx.getAuthentication())
				       .filter(auth -> auth instanceof JwtAuthenticationToken)
				       .map(auth -> {
					       Jwt jwt = ((JwtAuthenticationToken) auth).getToken();
					       String userId = jwt.getSubject();                       // who
					       String roles = jwt.getClaimAsString("roles");           // what they can do

					       // add them as headers so services can read them easily
					       return exchange.mutate().request(r -> r
							                                             .header("X-User-Id", userId == null ? "" : userId)
							                                             .header("X-User-Roles", roles == null ? "" : roles))
							              .build();
				       })
				       .defaultIfEmpty(exchange)         // no token (public page)? pass through unchanged
				       .flatMap(chain::filter);
	}
}
