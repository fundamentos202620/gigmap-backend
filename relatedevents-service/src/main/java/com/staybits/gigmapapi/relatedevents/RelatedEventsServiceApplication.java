package com.staybits.gigmapapi.relatedevents;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.staybits.gigmapapi")
public class RelatedEventsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(RelatedEventsServiceApplication.class, args);
    }
}
