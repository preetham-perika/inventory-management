package com.inventory.repository;

import com.inventory.model.StockMovement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @Query("""
            SELECT movement FROM StockMovement movement
            JOIN FETCH movement.product product
            JOIN FETCH product.owner owner
            WHERE owner.id = :ownerId
            ORDER BY movement.createdAt DESC
            """)
    List<StockMovement> findRecentByOwnerId(@Param("ownerId") Long ownerId);

    @Query("""
            SELECT movement FROM StockMovement movement
            JOIN FETCH movement.product product
            JOIN FETCH product.owner owner
            WHERE owner.id = :ownerId
              AND UPPER(product.productCode) = UPPER(:productCode)
            ORDER BY movement.createdAt DESC
            """)
    List<StockMovement> findByOwnerIdAndProductCode(
            @Param("ownerId") Long ownerId,
            @Param("productCode") String productCode
    );

    @Query("""
            SELECT movement FROM StockMovement movement
            JOIN FETCH movement.product product
            JOIN FETCH product.owner owner
            WHERE (:ownerId = -1L OR owner.id = :ownerId)
              AND (:inventoryTypeName = '' OR CAST(product.inventoryType AS string) = :inventoryTypeName)
            ORDER BY movement.createdAt DESC
            """)
    List<StockMovement> findAllForAdmin(
            @Param("ownerId") long ownerId,
            @Param("inventoryTypeName") String inventoryTypeName
    );

    void deleteByProductId(Long productId);
}
