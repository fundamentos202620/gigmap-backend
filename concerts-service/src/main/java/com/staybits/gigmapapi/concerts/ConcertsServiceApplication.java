package com.staybits.gigmapapi.concerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.staybits.gigmapapi")
@EnableScheduling
public class ConcertsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConcertsServiceApplication.class, args);
    }
}
