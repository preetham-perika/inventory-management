package com.inventory.repository;

import com.inventory.model.InventoryType;
import com.inventory.model.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            SELECT product FROM Product product
            JOIN FETCH product.owner owner
            WHERE owner.id = :ownerId
              AND UPPER(product.productCode) = UPPER(:productCode)
            """)
    Optional<Product> findByOwnerIdAndProductCodeIgnoreCase(
            @Param("ownerId") Long ownerId,
            @Param("productCode") String productCode
    );

    boolean existsByOwnerIdAndProductCodeIgnoreCase(Long ownerId, String productCode);

    @Query("SELECT product FROM Product product JOIN FETCH product.owner owner WHERE owner.id = :ownerId ORDER BY product.updatedAt DESC")
    List<Product> findAllByOwnerId(@Param("ownerId") Long ownerId);

    @Query("""
            SELECT product FROM Product product
            JOIN FETCH product.owner owner
            WHERE owner.id = :ownerId
              AND (LOWER(product.productCode) LIKE :searchPattern
                   OR LOWER(product.name) LIKE :searchPattern)
              AND (:categoryLower = '' OR LOWER(product.category) = :categoryLower)
              AND (:lowStockOnly = false OR product.quantity <= product.reorderLevel)
            ORDER BY product.updatedAt DESC, product.productCode ASC
            """)
    List<Product> searchByOwner(
            @Param("ownerId") Long ownerId,
            @Param("searchPattern") String searchPattern,
            @Param("categoryLower") String categoryLower,
            @Param("lowStockOnly") boolean lowStockOnly
    );

    @Query("SELECT DISTINCT product.category FROM Product product WHERE product.owner.id = :ownerId ORDER BY product.category ASC")
    List<String> findDistinctCategoriesByOwnerId(@Param("ownerId") Long ownerId);

    @Query("""
            SELECT product FROM Product product
            JOIN FETCH product.owner owner
            WHERE (:ownerId = -1L OR owner.id = :ownerId)
              AND (:inventoryTypeName = '' OR CAST(product.inventoryType AS string) = :inventoryTypeName)
              AND (LOWER(product.productCode) LIKE :searchPattern
                   OR LOWER(product.name) LIKE :searchPattern
                   OR LOWER(owner.email) LIKE :searchPattern
                   OR LOWER(owner.organizationName) LIKE :searchPattern)
              AND (:lowStockOnly = false OR product.quantity <= product.reorderLevel)
            ORDER BY product.updatedAt DESC, product.productCode ASC
            """)
    List<Product> searchAllForAdmin(
            @Param("ownerId") long ownerId,
            @Param("inventoryTypeName") String inventoryTypeName,
            @Param("searchPattern") String searchPattern,
            @Param("lowStockOnly") boolean lowStockOnly
    );

    @Query("SELECT product FROM Product product JOIN FETCH product.owner ORDER BY product.updatedAt DESC")
    List<Product> findAllWithOwnerOrderByUpdatedAtDesc();

    long countByInventoryType(InventoryType inventoryType);
}
