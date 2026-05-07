package com.swa.order_container;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
		"com.swa.order_container",
		"com.swa.order_application_service",
		"com.swa.order_dataaccess",
		"com.swa.order_domain_core",
		"com.swa.order_messaging",
})
@EnableJpaRepositories(basePackages = "com.swa.order_dataaccess.repository")
@EntityScan(basePackages = "com.swa.order_dataaccess.entity")
@EnableDiscoveryClient
public class OrderContainerApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderContainerApplication.class, args);
	}

}
