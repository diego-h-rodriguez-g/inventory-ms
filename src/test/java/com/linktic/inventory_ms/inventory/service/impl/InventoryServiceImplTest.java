package com.linktic.inventory_ms.inventory.service.impl;

import com.linktic.inventory_ms.event.InventoryEventPublisher;
import com.linktic.inventory_ms.event.dto.InventoryUpdatedEvent;
import com.linktic.inventory_ms.inventory.dto.InventoryDTO;
import com.linktic.inventory_ms.inventory.dto.InventoryResponse;
import com.linktic.inventory_ms.inventory.entity.InventoryEntity;
import com.linktic.inventory_ms.inventory.mapper.InventoryMapper;
import com.linktic.inventory_ms.inventory.repository.InventoryRepository;
import com.linktic.inventory_ms.inventory.util.ProductClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private ProductClient productClient;

    @Mock
    private InventoryEventPublisher inventoryEventPublisher;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private final Long productId = 1L;
    private InventoryEntity inventoryEntity;
    private InventoryDTO inventoryDTO;
    private InventoryResponse inventoryResponse;

    @BeforeEach
    void setUp() {
        inventoryEntity = InventoryEntity.builder()
                .id(1L)
                .productId(productId)
                .amount(100)
                .build();

        inventoryDTO = InventoryDTO.builder()
                .id(productId)
                .discount(10)
                .build();

        inventoryResponse = InventoryResponse.builder()
                .productId(productId)
                .name("Test Product")
                .price(BigDecimal.valueOf(99.99))
                .amount(90) // 100 - 10
                .build();
    }

    @Test
    void shouldReturnOkInGetInventoryByProductId() {
        Map<String, Object> productResponse = Map.of(
                "data", Map.of(
                        "attributes", Map.of(
                                "name", "Test Product",
                                "price", 99.99
                        )
                )
        );

        when(inventoryRepository.findByProductId(productId))
                .thenReturn(Optional.of(inventoryEntity));
        when(productClient.getProductById(productId)).thenReturn(productResponse);
        when(inventoryMapper.toResponse(any(InventoryEntity.class), anyMap()))
                .thenReturn(inventoryResponse);

        InventoryResponse response = inventoryService.getInventoryByProductId(productId);

        assertNotNull(response);
        assertEquals(productId, response.getProductId());
        assertEquals(90, response.getAmount());
        verify(inventoryRepository).findByProductId(productId);
        verify(productClient).getProductById(productId);
    }

    @Test
    void shouldReturnNotFoundInGetInventoryByProductId() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventoryService.getInventoryByProductId(productId));
        assertEquals("Product not found with id: " + productId, exception.getMessage());
    }

    @Test
    void shouldReturnOkInUpdateInventoryAfterPurchase() {
        when(inventoryRepository.findByProductId(productId))
                .thenReturn(Optional.of(inventoryEntity));
        when(inventoryRepository.save(any(InventoryEntity.class))).thenReturn(inventoryEntity);
        when(inventoryMapper.toResponse(any(InventoryEntity.class))).thenReturn(inventoryResponse);

        InventoryResponse response = inventoryService.updateInventoryAfterPurchase(inventoryDTO);

        assertNotNull(response);
        assertEquals(90, response.getAmount());
        verify(inventoryRepository).save(any(InventoryEntity.class));

        ArgumentCaptor<InventoryUpdatedEvent> eventCaptor =
                ArgumentCaptor.forClass(InventoryUpdatedEvent.class);
        verify(inventoryEventPublisher).publishInventoryUpdatedEvent(eventCaptor.capture());

        InventoryUpdatedEvent publishedEvent = eventCaptor.getValue();
        assertEquals(productId, publishedEvent.getProductId());
        assertEquals(90, publishedEvent.getNewQuantity());
    }

    @Test
    void shouldReturnNotFoundInUpdateInventoryAfterPurchase() {
        when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> inventoryService.updateInventoryAfterPurchase(inventoryDTO));
        assertEquals("Product not found with id: " + productId, exception.getMessage());
    }

    @Test
    void ShouldReturnErrorInUpdateInventoryAfterPurchase() {
        inventoryDTO.setDiscount(150);
        when(inventoryRepository.findByProductId(productId))
                .thenReturn(Optional.of(inventoryEntity));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> inventoryService.updateInventoryAfterPurchase(inventoryDTO));
        assertEquals("Insufficient amount in inventory", exception.getMessage());
    }

    @Test
    void shouldReturnErroInUpdateInventoryAfterPurchase() {
        inventoryDTO.setDiscount(-10); // Negative discount
        when(inventoryRepository.findByProductId(productId))
                .thenReturn(Optional.of(inventoryEntity));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> inventoryService.updateInventoryAfterPurchase(inventoryDTO));
        assertEquals("the amount to be deducted must be greater than zero", exception.getMessage());
    }
}