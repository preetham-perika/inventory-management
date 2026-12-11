package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.CreateProductRequest;
import com.inventory.dto.InventorySummaryResponse;
import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockAdjustmentRequest;
import com.inventory.dto.StockMovementResponse;
import com.inventory.dto.UpdateProductRequest;
import com.inventory.model.UserAccount;
import com.inventory.service.ProductService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/products")
@CrossOrigin(originPatterns = "http://localhost:*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<List<ProductResponse>> listProducts(
            @AuthenticationPrincipal UserAccount currentUser,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "false") boolean lowStockOnly
    ) {
        return ApiResponse.ok(
                "Products loaded",
                productService.listProducts(currentUser, search, category, lowStockOnly)
        );
    }

    @GetMapping("/summary")
    public ApiResponse<InventorySummaryResponse> summary(@AuthenticationPrincipal UserAccount currentUser) {
        return ApiResponse.ok("Summary loaded", productService.getSummary(currentUser));
    }

    @GetMapping("/categories")
    public ApiResponse<List<String>> categories(@AuthenticationPrincipal UserAccount currentUser) {
        return ApiResponse.ok("Categories loaded", productService.listCategories(currentUser));
    }

    @GetMapping("/movements")
    public ApiResponse<List<StockMovementResponse>> recentMovements(
            @AuthenticationPrincipal UserAccount currentUser,
            @RequestParam(defaultValue = "15") int limit
    ) {
        return ApiResponse.ok("Movements loaded", productService.getRecentMovements(currentUser, limit));
    }

    @GetMapping("/{productCode}")
    public ApiResponse<ProductResponse> getOne(
            @AuthenticationPrincipal UserAccount currentUser,
            @PathVariable String productCode
    ) {
        return ApiResponse.ok("Product loaded", productService.getByProductCode(currentUser, productCode));
    }

    @GetMapping("/{productCode}/movements")
    public ApiResponse<List<StockMovementResponse>> productMovements(
            @AuthenticationPrincipal UserAccount currentUser,
            @PathVariable String productCode
    ) {
        return ApiResponse.ok(
                "Product movements loaded",
                productService.getProductMovements(currentUser, productCode)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(
            @AuthenticationPrincipal UserAccount currentUser,
            @Valid @RequestBody CreateProductRequest createRequest,
            UriComponentsBuilder uriBuilder
    ) {
        ProductResponse createdProduct = productService.create(currentUser, createRequest);
        URI location = uriBuilder.path("/api/v1/products/{productCode}")
                .buildAndExpand(createdProduct.productCode())
                .toUri();
        return ResponseEntity.created(location).body(ApiResponse.created("Product created", createdProduct));
    }

    @PutMapping("/{productCode}")
    public ApiResponse<ProductResponse> update(
            @AuthenticationPrincipal UserAccount currentUser,
            @PathVariable String productCode,
            @Valid @RequestBody UpdateProductRequest updateRequest
    ) {
        return ApiResponse.ok("Product updated", productService.update(currentUser, productCode, updateRequest));
    }

    @PostMapping("/{productCode}/restock")
    public ApiResponse<ProductResponse> restock(
            @AuthenticationPrincipal UserAccount currentUser,
            @PathVariable String productCode,
            @Valid @RequestBody StockAdjustmentRequest adjustmentRequest
    ) {
        return ApiResponse.ok("Stock replenished", productService.restock(currentUser, productCode, adjustmentRequest));
    }

    @PostMapping("/{productCode}/sell")
    public ApiResponse<ProductResponse> sell(
            @AuthenticationPrincipal UserAccount currentUser,
            @PathVariable String productCode,
            @Valid @RequestBody StockAdjustmentRequest adjustmentRequest
    ) {
        return ApiResponse.ok("Stock sold", productService.sell(currentUser, productCode, adjustmentRequest));
    }

    @DeleteMapping("/{productCode}")
    public ApiResponse<Void> delete(
            @AuthenticationPrincipal UserAccount currentUser,
            @PathVariable String productCode
    ) {
        productService.delete(currentUser, productCode);
        return ApiResponse.ok("Product deleted", null);
    }
}
