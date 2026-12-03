package com.staybits.gigmapapi.communities;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.staybits.gigmapapi")
public class CommunitiesServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CommunitiesServiceApplication.class, args);
    }
}
