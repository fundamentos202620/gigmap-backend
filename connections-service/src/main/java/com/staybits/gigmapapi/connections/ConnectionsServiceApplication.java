package com.staybits.gigmapapi.connections;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.staybits.gigmapapi")
public class ConnectionsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConnectionsServiceApplication.class, args);
    }
}
