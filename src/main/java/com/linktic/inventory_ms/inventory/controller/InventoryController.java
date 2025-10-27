package com.linktic.inventory_ms.inventory.controller;

import com.linktic.inventory_ms.common.builder.JsonApiErrorResponseBuilder;
import com.linktic.inventory_ms.common.builder.JsonApiResponseBuilder;
import com.linktic.inventory_ms.inventory.dto.InventoryDTO;
import com.linktic.inventory_ms.inventory.dto.InventoryResponse;
import com.linktic.inventory_ms.inventory.dto.InventoryUpdateRequest;
import com.linktic.inventory_ms.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory", description = "Conjunto de operaciones sobre el recurso Inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    private final JsonApiResponseBuilder jsonApiResponseBuilder;

    private final JsonApiErrorResponseBuilder jsonApiErrorResponseBuilder;

    @Operation(
            summary = "Obtener inventario sobre un producto",
            description = "Retorna la cantidad existente sobre un producto.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Obtencipon de producto exitosa", content = @Content(schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "400", description = "Error de validación o de negocio", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @GetMapping("/v1/inventory/{productId}")
    public ResponseEntity<Map<String, Object>> getInventoryProductById(@PathVariable Long productId) {
        try {
            InventoryResponse response = inventoryService.getInventoryByProductId(productId);

            Map<String, Object> responseBody = jsonApiResponseBuilder.buildJsonApiSingleResponse(
                    "inventory",
                    response.getProductId().toString(),
                    Map.of(
                            "name", response.getName(),
                            "price", response.getPrice(),
                            "amount", response.getAmount()
                    ),
                    Map.of("self", "/linktic_inventory/api/v1/inventory/" + response.getProductId())
            );

            return ResponseEntity.ok(responseBody);
        } catch (RuntimeException e) {
            Map<String, Object> errorBody = jsonApiErrorResponseBuilder.buildSingleError(HttpStatus.NOT_FOUND, "Resource not found", e.getMessage());
            return ResponseEntity.status(404).body(errorBody);
        }
    }

    @Operation(
            summary = "Actualizar el inventario de un producto",
            description = "Actualiza la cantidad existente de un producto y publica un mensaje en consola.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Creación de producto exitosa", content = @Content(schema = @Schema(implementation = InventoryUpdateRequest.class))),
                    @ApiResponse(responseCode = "400", description = "Error de validación o de negocio", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @PatchMapping(path = "/v1/inventory/{productId}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> updateInventory(@PathVariable Long productId, @RequestBody InventoryUpdateRequest request) {
        try {
            System.out.println("request: " + request);
            InventoryDTO inventoryDTO = InventoryDTO.builder()
                    .id(productId)
                    .discount(request.getData().getAttributes().getDiscount())
                    .build();
            InventoryResponse response = inventoryService.updateInventoryAfterPurchase(inventoryDTO);

            Map<String, Object> responseBody = jsonApiResponseBuilder.buildJsonApiSingleResponse(
                    "inventory",
                    response.getProductId().toString(),
                    Map.of(
                            "amount", response.getAmount()
                    ),
                    Map.of("self", "/linktic_inventory/api/v1/inventory/" + response.getProductId())
            );
            return ResponseEntity.ok(responseBody);
        } catch (RuntimeException e) {
            Map<String, Object> errorBody = jsonApiErrorResponseBuilder.buildSingleError(HttpStatus.NOT_FOUND, "Resource not found", e.getMessage());
            return ResponseEntity.status(404).body(errorBody);
        }
    }
}
