package com.inventory.controller;

import com.inventory.dto.ApiResponse;
import com.inventory.dto.InventorySummaryResponse;
import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockMovementResponse;
import com.inventory.dto.UserSummaryResponse;
import com.inventory.model.InventoryType;
import com.inventory.service.AdminService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(originPatterns = "http://localhost:*")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/summary")
    public ApiResponse<InventorySummaryResponse> globalSummary() {
        return ApiResponse.ok("Global inventory summary loaded", adminService.getGlobalSummary());
    }

    @GetMapping("/users")
    public ApiResponse<List<UserSummaryResponse>> listAllUsers() {
        return ApiResponse.ok("Registered accounts loaded", adminService.listAllUsers());
    }

    @GetMapping("/products")
    public ApiResponse<List<ProductResponse>> listAllProducts(
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) InventoryType inventoryType,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean lowStockOnly
    ) {
        return ApiResponse.ok(
                "All customer products loaded",
                adminService.listAllProducts(ownerId, inventoryType, search, lowStockOnly)
        );
    }

    @GetMapping("/movements")
    public ApiResponse<List<StockMovementResponse>> listAllMovements(
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) InventoryType inventoryType,
            @RequestParam(defaultValue = "25") int limit
    ) {
        return ApiResponse.ok(
                "All stock movements loaded",
                adminService.listAllMovements(ownerId, inventoryType, limit)
        );
    }
}
