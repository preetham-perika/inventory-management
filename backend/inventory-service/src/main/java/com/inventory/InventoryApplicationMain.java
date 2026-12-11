package com.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class InventoryApplicationMain {

    private static final Logger log = LoggerFactory.getLogger(InventoryApplicationMain.class);

    public static void main(String[] args) {
        SpringApplication.run(InventoryApplicationMain.class, args);
        log.info("Inventory Management Service started on http://localhost:8790");
    }
}
