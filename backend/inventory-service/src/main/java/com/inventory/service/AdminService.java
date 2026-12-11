package com.inventory.service;

import com.inventory.dto.InventorySummaryResponse;
import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockMovementResponse;
import com.inventory.dto.UserSummaryResponse;
import com.inventory.model.InventoryType;
import com.inventory.model.Product;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockMovementRepository;
import com.inventory.repository.UserAccountRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserAccountRepository userAccountRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    public AdminService(
            UserAccountRepository userAccountRepository,
            ProductRepository productRepository,
            StockMovementRepository movementRepository
    ) {
        this.userAccountRepository = userAccountRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional(readOnly = true)
    public List<UserSummaryResponse> listAllUsers() {
        return userAccountRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(UserSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listAllProducts(
            Long ownerId,
            InventoryType inventoryType,
            String searchTerm,
            boolean lowStockOnly
    ) {
        long resolvedOwnerId = ownerId == null ? -1L : ownerId;
        String resolvedType = inventoryType == null ? "" : inventoryType.name();
        String searchPattern = ProductService.toLikePattern(searchTerm);
        return productRepository.searchAllForAdmin(resolvedOwnerId, resolvedType, searchPattern, lowStockOnly)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> listAllMovements(Long ownerId, InventoryType inventoryType, int limit) {
        long resolvedOwnerId = ownerId == null ? -1L : ownerId;
        String resolvedType = inventoryType == null ? "" : inventoryType.name();
        return movementRepository.findAllForAdmin(resolvedOwnerId, resolvedType).stream()
                .limit(Math.max(1, limit))
                .map(StockMovementResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventorySummaryResponse getGlobalSummary() {
        List<Product> allProducts = productRepository.findAllWithOwnerOrderByUpdatedAtDesc();
        return ProductService.summarizeProducts(allProducts);
    }
}
