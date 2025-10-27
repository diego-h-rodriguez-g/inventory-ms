package com.linktic.inventory_ms.inventory.mapper;

import com.linktic.inventory_ms.inventory.dto.InventoryResponse;
import com.linktic.inventory_ms.inventory.entity.InventoryEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class InventoryMapperTest {

    @InjectMocks
    private InventoryMapper inventoryMapper;

    private InventoryEntity inventoryEntity;
    private Map<String, Object> productAttributes;

    @BeforeEach
    void setUp() {
        inventoryEntity = InventoryEntity.builder()
                .id(1L)
                .productId(1001L)
                .amount(50)
                .build();

        productAttributes = new HashMap<>();
        productAttributes.put("name", "Test Product");
        productAttributes.put("price", "99.99");
    }

    @Test
    void toResponse_WithAttributes_ShouldMapCorrectly() {
        InventoryResponse response = inventoryMapper.toResponse(inventoryEntity, productAttributes);

        assertNotNull(response);
        assertEquals(inventoryEntity.getProductId(), response.getProductId());
        assertEquals(inventoryEntity.getAmount(), response.getAmount());
        assertEquals("Test Product", response.getName());
        assertEquals(new BigDecimal("99.99"), response.getPrice());
    }

    @Test
    void toResponse_WithoutAttributes_ShouldMapCorrectly() {
        InventoryResponse response = inventoryMapper.toResponse(inventoryEntity);

        assertNotNull(response);
        assertEquals(inventoryEntity.getProductId(), response.getProductId());
        assertEquals(inventoryEntity.getAmount(), response.getAmount());
        assertNull(response.getName());
        assertNull(response.getPrice());
    }
}