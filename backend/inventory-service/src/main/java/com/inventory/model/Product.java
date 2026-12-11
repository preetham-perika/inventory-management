package com.inventory.model;

import com.inventory.exception.InsufficientStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

/**
 * Core inventory item entity scoped to an owner and inventory vertical.
 */
@Entity
@Table(
        name = "products",
        uniqueConstraints = @UniqueConstraint(columnNames = {"owner_id", "product_code"})
)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private UserAccount owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private InventoryType inventoryType;

    @Column(name = "product_code", nullable = false, length = 64, updatable = false)
    private String productCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int reorderLevel;

    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Product() {
        // Required by JPA
    }

    public Product(
            UserAccount owner,
            InventoryType inventoryType,
            String productCode,
            String name,
            String category,
            BigDecimal unitPrice,
            int quantity,
            int reorderLevel
    ) {
        if (owner == null) {
            throw new IllegalArgumentException("owner is required");
        }
        this.owner = owner;
        this.inventoryType = inventoryType == null ? owner.getInventoryType() : inventoryType;
        this.productCode = normalizeProductCode(productCode);
        this.name = requireNonBlank(name, "name");
        this.category = requireNonBlank(category, "category");
        this.unitPrice = validatePrice(unitPrice);
        this.quantity = requireNonNegative(quantity, "quantity");
        this.reorderLevel = requireNonNegative(reorderLevel, "reorderLevel");
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public static String normalizeProductCode(String rawProductCode) {
        if (rawProductCode == null || rawProductCode.isBlank()) {
            throw new IllegalArgumentException("productCode is required");
        }
        return rawProductCode.strip().toUpperCase(Locale.ROOT);
    }

    public void addStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        this.quantity = Math.addExact(this.quantity, amount);
    }

    public void removeStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (amount > this.quantity) {
            throw new InsufficientStockException(this.productCode, this.quantity, amount);
        }
        this.quantity -= amount;
    }

    public void updateDetails(String name, String category, BigDecimal unitPrice, int reorderLevel) {
        this.name = requireNonBlank(name, "name");
        this.category = requireNonBlank(category, "category");
        this.unitPrice = validatePrice(unitPrice);
        this.reorderLevel = requireNonNegative(reorderLevel, "reorderLevel");
    }

    public BigDecimal stockValue() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.strip();
    }

    private static BigDecimal validatePrice(BigDecimal price) {
        if (price == null) {
            throw new IllegalArgumentException("unitPrice is required");
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("unitPrice cannot be negative");
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        return value;
    }

    public Long getId() { return id; }
    public UserAccount getOwner() { return owner; }
    public InventoryType getInventoryType() { return inventoryType; }
    public String getProductCode() { return productCode; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getReorderLevel() { return reorderLevel; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object otherObject) {
        if (this == otherObject) return true;
        if (!(otherObject instanceof Product otherProduct)) return false;
        Long thisOwnerId = owner != null ? owner.getId() : null;
        Long otherOwnerId = otherProduct.owner != null ? otherProduct.owner.getId() : null;
        return Objects.equals(thisOwnerId, otherOwnerId) && Objects.equals(productCode, otherProduct.productCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(owner != null ? owner.getId() : null, productCode);
    }
}
