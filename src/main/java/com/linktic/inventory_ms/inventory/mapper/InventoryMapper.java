package com.linktic.inventory_ms.inventory.mapper;

import com.linktic.inventory_ms.inventory.dto.InventoryResponse;
import com.linktic.inventory_ms.inventory.entity.InventoryEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class InventoryMapper {
    public InventoryResponse toResponse(InventoryEntity inventory, Map<String, Object> attributes) {
        return InventoryResponse.builder()
                .productId(inventory.getProductId())
                .amount(inventory.getAmount())
                .name(attributes.get("name").toString())
                .price(new BigDecimal(attributes.get("price").toString()))
                .build();
    }

    public InventoryResponse toResponse(InventoryEntity inventory) {
        return InventoryResponse.builder()
                .productId(inventory.getProductId())
                .amount(inventory.getAmount())
                .build();
    }
}
