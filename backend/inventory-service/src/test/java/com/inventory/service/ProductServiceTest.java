package com.inventory.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.inventory.dto.CreateProductRequest;
import com.inventory.dto.InventorySummaryResponse;
import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockAdjustmentRequest;
import com.inventory.dto.StockMovementResponse;
import com.inventory.dto.UpdateProductRequest;
import com.inventory.exception.DuplicateProductCodeException;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.model.InventoryType;
import com.inventory.model.MovementType;
import com.inventory.model.Role;
import com.inventory.model.UserAccount;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockMovementRepository;
import com.inventory.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository movementRepository;

    private UserAccount owner;
    private UserAccount otherOwner;

    @BeforeEach
    void cleanDatabase() {
        movementRepository.deleteAll();
        productRepository.deleteAll();
        userAccountRepository.deleteAll();

        owner = userAccountRepository.save(new UserAccount(
                "Sim Owner", "sim@test.local", "hash", "SimOrg", Role.CUSTOMER, InventoryType.SIM_INVENTORY));
        otherOwner = userAccountRepository.save(new UserAccount(
                "School Owner", "school@test.local", "hash", "SchoolOrg", Role.CUSTOMER, InventoryType.SCHOOL_STOCK));
    }

    @Test
    void createsSellsRestocksAndTracksMovementsPerOwner() {
        ProductResponse createdProduct = productService.create(owner, new CreateProductRequest(
                "sim-50", "5G SIM", "Prepaid SIM", new BigDecimal("250.00"), 10, 4));
        assertEquals("SIM-50", createdProduct.productCode());
        assertEquals(InventoryType.SIM_INVENTORY, createdProduct.inventoryType());

        ProductResponse afterSale = productService.sell(owner, "sim-50", new StockAdjustmentRequest(7, "Retail order"));
        assertEquals(3, afterSale.quantity());
        assertTrue(afterSale.lowStock());

        ProductResponse afterRestock = productService.restock(owner, "SIM-50", new StockAdjustmentRequest(5, "New batch"));
        assertEquals(8, afterRestock.quantity());

        List<StockMovementResponse> movements = productService.getProductMovements(owner, "SIM-50");
        assertEquals(3, movements.size());
        assertEquals(MovementType.RESTOCK, movements.get(0).type());
        assertEquals(MovementType.SALE, movements.get(1).type());
        assertEquals(MovementType.INITIAL, movements.get(2).type());

        InventorySummaryResponse summary = productService.getSummary(owner);
        assertEquals(1, summary.totalProducts());
        assertEquals(8, summary.totalUnits());
        assertEquals(new BigDecimal("2000.00"), summary.totalStockValue());
        assertTrue(productService.listProducts(otherOwner, null, null, false).isEmpty());
    }

    @Test
    void isolatesDuplicateCodesPerOwnerAndEnforcesStockRules() {
        productService.create(owner, new CreateProductRequest(
                "ITEM-60", "Router", "Routers", new BigDecimal("4200.00"), 2, 2));
        // Another tenant can reuse the same code without conflict
        ProductResponse otherTenantItem = productService.create(otherOwner, new CreateProductRequest(
                "ITEM-60", "Lab Kit", "Lab", new BigDecimal("1200.00"), 4, 1));
        assertEquals("ITEM-60", otherTenantItem.productCode());

        assertThrows(DuplicateProductCodeException.class, () -> productService.create(owner,
                new CreateProductRequest(" item-60 ", "Router Dup", "Routers", BigDecimal.TEN, 1, 1)));
        assertThrows(InsufficientStockException.class, () -> productService.sell(owner,
                "ITEM-60", new StockAdjustmentRequest(5, "Too many")));
        assertThrows(ProductNotFoundException.class, () -> productService.getByProductCode(owner, "UNKNOWN"));
    }

    @Test
    void updatesAndDeletesProduct() {
        productService.create(owner, new CreateProductRequest(
                "HUB-70", "Modem", "Routers", new BigDecimal("900.00"), 5, 2));
        ProductResponse updatedProduct = productService.update(owner, "HUB-70",
                new UpdateProductRequest("5G Modem Pro", "Routers", new BigDecimal("1100.00"), 3));
        assertEquals("5G Modem Pro", updatedProduct.name());
        assertEquals(new BigDecimal("5500.00"), updatedProduct.stockValue());

        productService.delete(owner, "HUB-70");
        assertTrue(productService.listProducts(owner, null, null, false).isEmpty());
    }
}
