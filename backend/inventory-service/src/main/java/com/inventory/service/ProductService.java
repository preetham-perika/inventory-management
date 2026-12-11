package com.inventory.service;

import com.inventory.dto.CreateProductRequest;
import com.inventory.dto.InventorySummaryResponse;
import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockAdjustmentRequest;
import com.inventory.dto.StockMovementResponse;
import com.inventory.dto.UpdateProductRequest;
import com.inventory.exception.DuplicateProductCodeException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.model.MovementType;
import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.model.UserAccount;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.StockMovementRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.function.ObjIntConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    public ProductService(ProductRepository productRepository, StockMovementRepository movementRepository) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts(
            UserAccount owner,
            String searchTerm,
            String category,
            boolean lowStockOnly
    ) {
        String searchPattern = toLikePattern(searchTerm);
        String categoryLower = (category == null || category.isBlank() || "ALL".equalsIgnoreCase(category))
                ? ""
                : category.strip().toLowerCase(Locale.ROOT);
        return productRepository.searchByOwner(owner.getId(), searchPattern, categoryLower, lowStockOnly)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> listCategories(UserAccount owner) {
        return productRepository.findDistinctCategoriesByOwnerId(owner.getId());
    }

    @Transactional(readOnly = true)
    public ProductResponse getByProductCode(UserAccount owner, String rawProductCode) {
        return ProductResponse.from(findProductOrThrow(owner, rawProductCode));
    }

    @Transactional
    public ProductResponse create(UserAccount owner, CreateProductRequest createRequest) {
        String normalizedCode = Product.normalizeProductCode(createRequest.productCode());
        if (productRepository.existsByOwnerIdAndProductCodeIgnoreCase(owner.getId(), normalizedCode)) {
            throw new DuplicateProductCodeException(normalizedCode);
        }
        Product savedProduct = productRepository.save(new Product(
                owner,
                owner.getInventoryType(),
                normalizedCode,
                createRequest.name(),
                createRequest.category(),
                createRequest.unitPrice(),
                createRequest.quantity(),
                createRequest.reorderLevel()
        ));
        if (savedProduct.getQuantity() > 0) {
            movementRepository.save(new StockMovement(
                    savedProduct,
                    MovementType.INITIAL,
                    savedProduct.getQuantity(),
                    savedProduct.getQuantity(),
                    "Initial stock entry"
            ));
        }
        log.info("Created product owner={} vertical={} productCode={} qty={}",
                owner.getEmail(), savedProduct.getInventoryType(), savedProduct.getProductCode(), savedProduct.getQuantity());
        return ProductResponse.from(savedProduct);
    }

    @Transactional
    public ProductResponse update(UserAccount owner, String rawProductCode, UpdateProductRequest updateRequest) {
        Product product = findProductOrThrow(owner, rawProductCode);
        product.updateDetails(
                updateRequest.name(),
                updateRequest.category(),
                updateRequest.unitPrice(),
                updateRequest.reorderLevel()
        );
        Product savedProduct = productRepository.save(product);
        log.info("Updated product owner={} productCode={} name='{}' unitPrice={}",
                owner.getEmail(), savedProduct.getProductCode(), savedProduct.getName(), savedProduct.getUnitPrice());
        return ProductResponse.from(savedProduct);
    }

    @Transactional
    public ProductResponse restock(UserAccount owner, String rawProductCode, StockAdjustmentRequest adjustmentRequest) {
        return applyStockMovement(
                owner,
                rawProductCode,
                adjustmentRequest,
                MovementType.RESTOCK,
                adjustmentRequest.amount(),
                "Stock replenished",
                Product::addStock
        );
    }

    @Transactional
    public ProductResponse sell(UserAccount owner, String rawProductCode, StockAdjustmentRequest adjustmentRequest) {
        ProductResponse response = applyStockMovement(
                owner,
                rawProductCode,
                adjustmentRequest,
                MovementType.SALE,
                -adjustmentRequest.amount(),
                "Units sold",
                Product::removeStock
        );
        if (response.lowStock()) {
            log.warn("Low stock alert owner={} productCode={}: qty={} <= reorderLevel={}",
                    owner.getEmail(), response.productCode(), response.quantity(), response.reorderLevel());
        }
        return response;
    }

    @Transactional
    public void delete(UserAccount owner, String rawProductCode) {
        Product product = findProductOrThrow(owner, rawProductCode);
        movementRepository.deleteByProductId(product.getId());
        productRepository.delete(product);
        log.info("Deleted product owner={} productCode={}", owner.getEmail(), product.getProductCode());
    }

    @Transactional(readOnly = true)
    public InventorySummaryResponse getSummary(UserAccount owner) {
        List<Product> ownerProducts = productRepository.findAllByOwnerId(owner.getId());
        return summarizeProducts(ownerProducts);
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getRecentMovements(UserAccount owner, int limit) {
        return movementRepository.findRecentByOwnerId(owner.getId()).stream()
                .limit(Math.max(1, limit))
                .map(StockMovementResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StockMovementResponse> getProductMovements(UserAccount owner, String rawProductCode) {
        String normalizedCode = Product.normalizeProductCode(rawProductCode);
        findProductOrThrow(owner, normalizedCode);
        return movementRepository.findByOwnerIdAndProductCode(owner.getId(), normalizedCode).stream()
                .map(StockMovementResponse::from)
                .toList();
    }

    public static InventorySummaryResponse summarizeProducts(List<Product> products) {
        long totalUnits = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        long lowStockCount = 0;
        long outOfStockCount = 0;

        for (Product product : products) {
            totalUnits += product.getQuantity();
            totalValue = totalValue.add(product.stockValue());
            if (product.getQuantity() == 0) {
                outOfStockCount++;
            }
            if (product.isLowStock()) {
                lowStockCount++;
            }
        }
        return new InventorySummaryResponse(products.size(), totalUnits, totalValue, lowStockCount, outOfStockCount);
    }

    private ProductResponse applyStockMovement(
            UserAccount owner,
            String rawProductCode,
            StockAdjustmentRequest adjustmentRequest,
            MovementType movementType,
            int quantityDelta,
            String defaultNote,
            ObjIntConsumer<Product> stockMutator
    ) {
        Product product = findProductOrThrow(owner, rawProductCode);
        stockMutator.accept(product, adjustmentRequest.amount());
        Product savedProduct = productRepository.save(product);
        String note = (adjustmentRequest.note() == null || adjustmentRequest.note().isBlank())
                ? defaultNote
                : adjustmentRequest.note();
        movementRepository.save(new StockMovement(
                savedProduct, movementType, quantityDelta, savedProduct.getQuantity(), note));
        log.info("{} owner={} productCode={} delta={} -> newQty={} note='{}'",
                movementType, owner.getEmail(), savedProduct.getProductCode(), quantityDelta, savedProduct.getQuantity(), note);
        return ProductResponse.from(savedProduct);
    }

    private Product findProductOrThrow(UserAccount owner, String rawProductCode) {
        String normalizedCode = Product.normalizeProductCode(rawProductCode);
        return productRepository.findByOwnerIdAndProductCodeIgnoreCase(owner.getId(), normalizedCode)
                .orElseThrow(() -> new ProductNotFoundException(normalizedCode));
    }

    public static String toLikePattern(String value) {
        return (value == null || value.isBlank())
                ? "%"
                : "%" + value.strip().toLowerCase(Locale.ROOT) + "%";
    }
}
