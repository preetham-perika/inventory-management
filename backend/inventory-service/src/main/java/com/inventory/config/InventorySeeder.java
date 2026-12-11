package com.inventory.config;

import com.inventory.dto.CreateProductRequest;
import com.inventory.dto.StockAdjustmentRequest;
import com.inventory.model.InventoryType;
import com.inventory.model.Role;
import com.inventory.model.UserAccount;
import com.inventory.repository.UserAccountRepository;
import com.inventory.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!test")
public class InventorySeeder {

    private static final Logger log = LoggerFactory.getLogger(InventorySeeder.class);

    @Bean
    CommandLineRunner seedMultiVerticalInventory(
            UserAccountRepository userRepository,
            PasswordEncoder passwordEncoder,
            ProductService productService
    ) {
        return args -> {
            long existingUsers = userRepository.count();
            if (existingUsers > 0) {
                log.info("Skipping inventory seed: {} account(s) already exist", existingUsers);
                return;
            }

            userRepository.save(new UserAccount(
                    "Platform Administrator",
                    "admin@inventory.local",
                    passwordEncoder.encode("Admin@123"),
                    "Inventory HQ",
                    Role.ADMIN,
                    InventoryType.GENERAL_RETAIL
            ));

            UserAccount simOwner = userRepository.save(new UserAccount(
                    "Riya Telecom",
                    "sim@telecomhub.local",
                    passwordEncoder.encode("Customer@123"),
                    "TelecomHub Distributors",
                    Role.CUSTOMER,
                    InventoryType.SIM_INVENTORY
            ));
            UserAccount schoolOwner = userRepository.save(new UserAccount(
                    "Arjun Principal",
                    "school@oakridge.local",
                    passwordEncoder.encode("Customer@123"),
                    "Oakridge Academy",
                    Role.CUSTOMER,
                    InventoryType.SCHOOL_STOCK
            ));
            UserAccount bankOwner = userRepository.save(new UserAccount(
                    "Meera Operations",
                    "bank@metrobank.local",
                    passwordEncoder.encode("Customer@123"),
                    "MetroBank Operations",
                    Role.CUSTOMER,
                    InventoryType.BANKING_INVENTORY
            ));
            UserAccount constructionOwner = userRepository.save(new UserAccount(
                    "Vikram Site Lead",
                    "build@apexbuild.local",
                    passwordEncoder.encode("Customer@123"),
                    "ApexBuild Contractors",
                    Role.CUSTOMER,
                    InventoryType.CONSTRUCTION_INVENTORY
            ));

            seedOwnerItems(productService, simOwner, List.of(
                    new CreateProductRequest("SIM-5G-101", "5G Prepaid SIM Pack", "Prepaid SIM", new BigDecimal("99.00"), 120, 25),
                    new CreateProductRequest("SIM-ROUTER-102", "4G LTE WiFi Router", "Routers & Modems", new BigDecimal("2199.00"), 4, 5)
            ));
            productService.sell(simOwner, "SIM-5G-101", new StockAdjustmentRequest(15, "Retail dealer batch #12"));

            seedOwnerItems(productService, schoolOwner, List.of(
                    new CreateProductRequest("SCH-LAB-201", "Physics Lab Kit", "Lab Equipment", new BigDecimal("1850.00"), 18, 5),
                    new CreateProductRequest("SCH-TEXT-202", "Grade 10 Math Textbook", "Textbooks", new BigDecimal("420.00"), 0, 10)
            ));

            seedOwnerItems(productService, bankOwner, List.of(
                    new CreateProductRequest("BNK-CARD-301", "EMV Chip Debit Card Blank", "Payment Cards", new BigDecimal("145.00"), 250, 40),
                    new CreateProductRequest("BNK-POS-302", "Wireless POS Terminal", "POS Terminals", new BigDecimal("6499.00"), 3, 4)
            ));
            productService.restock(bankOwner, "BNK-CARD-301", new StockAdjustmentRequest(50, "Mint vault batch #09"));

            seedOwnerItems(productService, constructionOwner, List.of(
                    new CreateProductRequest("CON-CEM-401", "OPC 53 Grade Cement (50kg)", "Cement & Concrete", new BigDecimal("395.00"), 85, 20),
                    new CreateProductRequest("CON-HELM-402", "Industrial Safety Helmet", "Safety Gear", new BigDecimal("280.00"), 6, 8)
            ));

            log.info("Seeded 1 admin and 4 vertical customer accounts with sample stock");
        };
    }

    private void seedOwnerItems(
            ProductService productService,
            UserAccount owner,
            List<CreateProductRequest> requests
    ) {
        for (CreateProductRequest request : requests) {
            productService.create(owner, request);
        }
    }
}
