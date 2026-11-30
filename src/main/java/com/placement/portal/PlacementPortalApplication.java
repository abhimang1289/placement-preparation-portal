package com.placement.portal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Placement Preparation Portal.
 * Spring Boot starts an embedded Tomcat server, creates the database
 * tables from the @Entity classes, and serves the pages in
 * src/main/resources/static on http://localhost:8080
 */
@SpringBootApplication
public class PlacementPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlacementPortalApplication.class, args);
    }
}
