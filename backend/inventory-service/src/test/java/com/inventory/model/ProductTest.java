package com.inventory.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.inventory.exception.InsufficientStockException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductTest {

    private static UserAccount sampleOwner() {
        return new UserAccount(
                "Test Owner",
                "owner@telecom.local",
                "hashed-password",
                "Telecom Hub",
                Role.CUSTOMER,
                InventoryType.SIM_INVENTORY
        );
    }

    @Test
    void normalizesProductCodeAndScalesPrice() {
        UserAccount owner = sampleOwner();
        Product product = new Product(
                owner, InventoryType.SIM_INVENTORY, " sim-10 ", " 5G SIM ", " Prepaid ",
                new BigDecimal("499.5"), 10, 3
        );
        assertEquals("SIM-10", product.getProductCode());
        assertEquals("5G SIM", product.getName());
        assertEquals("Prepaid", product.getCategory());
        assertEquals(new BigDecimal("499.50"), product.getUnitPrice());
        assertEquals(new BigDecimal("4995.00"), product.stockValue());
        assertFalse(product.isLowStock());
    }

    @Test
    void rejectsInvalidConstructorInputs() {
        UserAccount owner = sampleOwner();
        assertThrows(IllegalArgumentException.class,
                () -> new Product(null, InventoryType.SIM_INVENTORY, "SIM-1", "SIM", "Prepaid", BigDecimal.TEN, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(owner, InventoryType.SIM_INVENTORY, " ", "SIM", "Prepaid", BigDecimal.TEN, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(owner, InventoryType.SIM_INVENTORY, "SIM-1", "SIM", "Prepaid", null, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(owner, InventoryType.SIM_INVENTORY, "SIM-1", "SIM", "Prepaid", new BigDecimal("-1.00"), 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Product(owner, InventoryType.SIM_INVENTORY, "SIM-1", "SIM", "Prepaid", BigDecimal.ONE, -1, 1));
    }

    @Test
    void handlesStockAdditionsRemovalsAndOverflow() {
        UserAccount owner = sampleOwner();
        Product product = new Product(
                owner, InventoryType.SIM_INVENTORY, "CABLE-2", "Cable", "Accessories",
                new BigDecimal("199.00"), 5, 5
        );
        assertTrue(product.isLowStock());

        product.addStock(5);
        assertEquals(10, product.getQuantity());
        assertFalse(product.isLowStock());

        product.removeStock(6);
        assertEquals(4, product.getQuantity());
        assertTrue(product.isLowStock());

        assertThrows(InsufficientStockException.class, () -> product.removeStock(10));
        assertThrows(ArithmeticException.class, () -> product.addStock(Integer.MAX_VALUE));
    }
}
