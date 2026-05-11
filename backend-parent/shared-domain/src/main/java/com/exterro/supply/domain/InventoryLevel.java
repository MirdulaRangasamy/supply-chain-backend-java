package com.exterro.supply.domain;


public record InventoryLevel(
        String sku,
        String productName,
        int quantityOnHand,
        String warehouseLocation
) {}
