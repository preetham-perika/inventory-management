package com.inventory.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Locale;

/**
 * Authenticated platform user (Customer or Admin) tied to an organization and inventory vertical.
 */
@Entity
@Table(name = "users")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(nullable = false, length = 120)
    private String passwordHash;

    @Column(nullable = false, length = 150)
    private String organizationName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private InventoryType inventoryType;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected UserAccount() {
        // Required by JPA
    }

    public UserAccount(
            String fullName,
            String email,
            String passwordHash,
            String organizationName,
            Role role,
            InventoryType inventoryType
    ) {
        this.fullName = requireNonBlank(fullName, "fullName");
        this.email = normalizeEmail(email);
        this.passwordHash = requireNonBlank(passwordHash, "passwordHash");
        this.organizationName = requireNonBlank(organizationName, "organizationName");
        this.role = role == null ? Role.CUSTOMER : role;
        this.inventoryType = inventoryType == null ? InventoryType.GENERAL_RETAIL : inventoryType;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public static String normalizeEmail(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new IllegalArgumentException("email is required");
        }
        return rawEmail.strip().toLowerCase(Locale.ROOT);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.strip();
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getOrganizationName() { return organizationName; }
    public Role getRole() { return role; }
    public InventoryType getInventoryType() { return inventoryType; }
    public Instant getCreatedAt() { return createdAt; }
}
