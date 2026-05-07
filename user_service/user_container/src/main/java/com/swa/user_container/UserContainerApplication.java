package com.swa.user_container;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.swa.user_container",
        "com.swa.user_application_service",
        "com.swa.user_dataaccess",
        "com.swa.user_domain_core",
        "com.swa.user_messaging",
})
@EnableJpaRepositories(basePackages = "com.swa.user_dataaccess.repository")
@EntityScan(basePackages = "com.swa.user_dataaccess.entity")
@EnableDiscoveryClient
public class UserContainerApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserContainerApplication.class, args);
    }

}
