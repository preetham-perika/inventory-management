package com.inventory.service;

import com.inventory.dto.InventoryVerticalInfo;
import com.inventory.dto.ProductResponse;
import com.inventory.dto.PublicOverviewResponse;
import com.inventory.model.InventoryType;
import com.inventory.model.Product;
import com.inventory.model.Role;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.UserAccountRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PublicShowcaseService {

    private final UserAccountRepository userAccountRepository;
    private final ProductRepository productRepository;

    public PublicShowcaseService(UserAccountRepository userAccountRepository, ProductRepository productRepository) {
        this.userAccountRepository = userAccountRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public PublicOverviewResponse getOverview() {
        List<Product> allProducts = productRepository.findAllWithOwnerOrderByUpdatedAtDesc();
        long totalUnits = allProducts.stream().mapToLong(Product::getQuantity).sum();
        long totalOrganizations = userAccountRepository.countByRole(Role.CUSTOMER);

        List<InventoryVerticalInfo> verticals = Arrays.stream(InventoryType.values())
                .map(type -> new InventoryVerticalInfo(
                        type.name(),
                        type.getDisplayName(),
                        type.getDescription(),
                        type.getCodePrefix(),
                        type.getUnitLabel(),
                        type.getSuggestedCategories(),
                        productRepository.countByInventoryType(type)
                ))
                .toList();

        List<ProductResponse> featuredProducts = allProducts.stream()
                .limit(6)
                .map(ProductResponse::from)
                .toList();

        return new PublicOverviewResponse(
                totalOrganizations,
                allProducts.size(),
                totalUnits,
                verticals,
                featuredProducts
        );
    }
}
