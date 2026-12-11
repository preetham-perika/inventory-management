package com.inventory.model;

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
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Immutable audit log entry recording every stock change on a product.
 */
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private MovementType type;

    @Column(nullable = false)
    private int quantityDelta;

    @Column(nullable = false)
    private int resultingQuantity;

    @Column(length = 255)
    private String note;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected StockMovement() {
        // Required by JPA
    }

    public StockMovement(Product product, MovementType type, int quantityDelta, int resultingQuantity, String note) {
        this.product = product;
        this.type = type;
        this.quantityDelta = quantityDelta;
        this.resultingQuantity = resultingQuantity;
        this.note = note == null ? "" : note.strip();
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public MovementType getType() { return type; }
    public int getQuantityDelta() { return quantityDelta; }
    public int getResultingQuantity() { return resultingQuantity; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
