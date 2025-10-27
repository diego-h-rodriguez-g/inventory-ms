package com.linktic.inventory_ms.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Recurso producto en formato JSON:API")
public class InventoryDTO {

    @Schema(description = "Identificador único del producto")
    @Positive
    private Long id;
    @Schema(description = "Cantidad de unidades que serán descontadas")
    @PositiveOrZero
    private Integer discount;

}
