package com.omnicare;

import com.omnicare.domain.Domain;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackageClasses = Domain.class)
@EnableJpaRepositories(basePackages = "com.omnicare.persistence")
public class OmniCareApplication {
    public static void main(String[] args) {
        SpringApplication.run(OmniCareApplication.class, args);
    }
}
