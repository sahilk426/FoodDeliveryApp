package com.foodapp.infra_config_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class InfraConfigServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InfraConfigServiceApplication.class, args);
	}

}
