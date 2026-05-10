package com.aijunction.optimization;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AiJunctionOptimizationApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiJunctionOptimizationApplication.class, args);
    }
}
