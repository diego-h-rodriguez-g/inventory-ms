package com.linktic.inventory_ms.inventory.controller;

import com.linktic.inventory_ms.common.builder.JsonApiErrorResponseBuilder;
import com.linktic.inventory_ms.common.builder.JsonApiResponseBuilder;
import com.linktic.inventory_ms.inventory.dto.InventoryDTO;
import com.linktic.inventory_ms.inventory.dto.InventoryResponse;
import com.linktic.inventory_ms.inventory.dto.InventoryUpdateRequest;
import com.linktic.inventory_ms.inventory.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private JsonApiResponseBuilder jsonApiResponseBuilder;

    @Mock
    private JsonApiErrorResponseBuilder jsonApiErrorResponseBuilder;

    @InjectMocks
    private InventoryController inventoryController;

    private final Long productId = 1L;
    private InventoryResponse inventoryResponse;
    private InventoryUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        inventoryResponse = InventoryResponse.builder()
                .productId(productId)
                .name("Test Product")
                .price(BigDecimal.TEN)
                .amount(50)
                .build();

        updateRequest = new InventoryUpdateRequest();
        InventoryUpdateRequest.DataPayload dataPayload = new InventoryUpdateRequest.DataPayload();
        dataPayload.setType("inventory");
        InventoryDTO inventoryDTO = new InventoryDTO();
        inventoryDTO.setDiscount(5);
        dataPayload.setAttributes(inventoryDTO);
        updateRequest.setData(dataPayload);
    }

    @Test
    void shouldReturnOkInGetInventoryProductById() {
        when(inventoryService.getInventoryByProductId(productId)).thenReturn(inventoryResponse);
        when(jsonApiResponseBuilder.buildJsonApiSingleResponse(any(), any(), any(), any()))
                .thenReturn(Map.of("data", Map.of("id", productId)));

        ResponseEntity<Map<String, Object>> response =
                inventoryController.getInventoryProductById(productId);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("data"));
    }

    @Test
    void shouldReturnErrorInGetInventoryProductByIdWhenProductNotFound() {
        String errorMessage = "Product not found";
        when(inventoryService.getInventoryByProductId(productId))
                .thenThrow(new RuntimeException(errorMessage));
        when(jsonApiErrorResponseBuilder.buildSingleError(any(), any(), any()))
                .thenReturn(Map.of("errors", Map.of("detail", errorMessage)));

        ResponseEntity<Map<String, Object>> response =
                inventoryController.getInventoryProductById(productId);

        assertNotNull(response);
        assertEquals(404, response.getStatusCodeValue());
        assertTrue(response.getBody().containsKey("errors"));
    }

    @Test
    void shouldInventoryInUpdateInventory() {
        when(inventoryService.updateInventoryAfterPurchase(any(InventoryDTO.class)))
                .thenReturn(inventoryResponse);
        when(jsonApiResponseBuilder.buildJsonApiSingleResponse(any(), any(), any(), any()))
                .thenReturn(Map.of("data", Map.of("id", productId)));

        ResponseEntity<Object> response =
                inventoryController.updateInventory(productId, updateRequest);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("data"));
    }

    @Test
    void shouldReturnErrorInUpdateInventoryWhenProductNotFound() {
        String errorMessage = "Product not found";
        when(inventoryService.updateInventoryAfterPurchase(any(InventoryDTO.class)))
                .thenThrow(new RuntimeException(errorMessage));
        when(jsonApiErrorResponseBuilder.buildSingleError(any(), any(), any()))
                .thenReturn(Map.of("errors", Map.of("detail", errorMessage)));

        ResponseEntity<Object> response =
                inventoryController.updateInventory(productId, updateRequest);

        assertNotNull(response);
        assertEquals(404, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("errors"));
    }

    @Test
    void shouldReturnErrorInUpdateInventoryWhenInsufficientAmountInInventory() {
        String errorMessage = "Insufficient amount in inventory";
        when(inventoryService.updateInventoryAfterPurchase(any(InventoryDTO.class)))
                .thenThrow(new IllegalArgumentException(errorMessage));
        when(jsonApiErrorResponseBuilder.buildSingleError(any(), any(), any()))
                .thenReturn(Map.of("errors", Map.of("detail", errorMessage)));

        ResponseEntity<Object> response =
                inventoryController.updateInventory(productId, updateRequest);

        assertNotNull(response);
        assertEquals(404, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("errors"));
    }
}