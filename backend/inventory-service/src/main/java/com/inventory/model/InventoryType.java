package com.inventory.model;

import java.util.List;

/**
 * Supported industry inventory verticals selectable during registration.
 */
public enum InventoryType {
    SIM_INVENTORY(
            "SIM & Telecom Inventory",
            "Track prepaid SIM packs, eSIM vouchers, routers, and telecom kits.",
            "SIM-",
            "packs",
            List.of("Prepaid SIM", "eSIM Vouchers", "Routers & Modems", "Starter Kits")
    ),
    SCHOOL_STOCK(
            "School Stock Inventory",
            "Manage textbooks, laboratory kits, uniforms, and classroom supplies.",
            "SCH-",
            "items",
            List.of("Textbooks", "Lab Equipment", "Uniforms", "Stationery")
    ),
    BANKING_INVENTORY(
            "Banking & Branch Inventory",
            "Control debit cards, cheque books, POS terminals, and hardware tokens.",
            "BNK-",
            "units",
            List.of("Payment Cards", "Cheque Books", "POS Terminals", "Security Tokens")
    ),
    CONSTRUCTION_INVENTORY(
            "Construction Materials",
            "Monitor cement bags, steel rods, aggregates, tools, and safety gear.",
            "CON-",
            "units",
            List.of("Cement & Concrete", "Steel & Rebar", "Safety Gear", "Power Tools")
    ),
    GENERAL_RETAIL(
            "General Retail & Warehouse",
            "Flexible stock control for electronics, accessories, and retail goods.",
            "RET-",
            "units",
            List.of("Peripherals", "Displays", "Accessories", "Storage")
    );

    private final String displayName;
    private final String description;
    private final String codePrefix;
    private final String unitLabel;
    private final List<String> suggestedCategories;

    InventoryType(
            String displayName,
            String description,
            String codePrefix,
            String unitLabel,
            List<String> suggestedCategories
    ) {
        this.displayName = displayName;
        this.description = description;
        this.codePrefix = codePrefix;
        this.unitLabel = unitLabel;
        this.suggestedCategories = suggestedCategories;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public String getCodePrefix() { return codePrefix; }
    public String getUnitLabel() { return unitLabel; }
    public List<String> getSuggestedCategories() { return suggestedCategories; }
}
