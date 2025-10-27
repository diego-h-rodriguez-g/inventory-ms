package com.linktic.inventory_ms.inventory.service;

import com.linktic.inventory_ms.inventory.dto.InventoryDTO;
import com.linktic.inventory_ms.inventory.dto.InventoryResponse;

public interface InventoryService {
    InventoryResponse getInventoryByProductId(Long productId);

    InventoryResponse updateInventoryAfterPurchase(InventoryDTO inventoryDTO);
}

