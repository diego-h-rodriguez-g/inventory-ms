package com.linktic.inventory_ms.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Recurso Inventario en formato JSON:API")
public class InventoryUpdateRequest {
    private DataPayload data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Objeto data del recurso inventario en formato JSON:API")
    public static class DataPayload {
        @Schema(description = "Tipo del recurso")
        private String type;
        @Schema(description = "Recurso producto en formato JSON:API")
        private InventoryDTO attributes;
    }
}
