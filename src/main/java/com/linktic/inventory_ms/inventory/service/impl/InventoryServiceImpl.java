package com.linktic.inventory_ms.inventory.service.impl;

import com.linktic.inventory_ms.event.InventoryEventPublisher;
import com.linktic.inventory_ms.event.dto.InventoryUpdatedEvent;
import com.linktic.inventory_ms.inventory.dto.InventoryDTO;
import com.linktic.inventory_ms.inventory.dto.InventoryResponse;
import com.linktic.inventory_ms.inventory.dto.InventoryUpdateRequest;
import com.linktic.inventory_ms.inventory.entity.InventoryEntity;
import com.linktic.inventory_ms.inventory.mapper.InventoryMapper;
import com.linktic.inventory_ms.inventory.repository.InventoryRepository;
import com.linktic.inventory_ms.inventory.service.InventoryService;
import com.linktic.inventory_ms.inventory.util.ProductClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryMapper inventoryMapper;
    private final InventoryRepository inventoryRepository;
    private final ProductClient productClient;
    private final InventoryEventPublisher inventoryEventPublisher;

    @Override
    public InventoryResponse getInventoryByProductId(Long productId) {
        log.info("A new get product inventory request by id: {} has been started.", productId);

        InventoryEntity inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));

        Map<String, Object> response = productClient.getProductById(productId);

        Map<String, Object> data = (Map<String, Object>) response.get("data");

        Map<String, Object> attributes = (Map<String, Object>) data.get("attributes");

        return inventoryMapper.toResponse(inventory, attributes);
    }

    @Override
    @Transactional
    public InventoryResponse updateInventoryAfterPurchase(InventoryDTO inventoryDTO) {
        log.info("A new update product inventory request by id has been started with the following data: {} ", inventoryDTO);

        InventoryEntity inventory = inventoryRepository.findByProductId(inventoryDTO.getId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + inventoryDTO.getId()));

        if (inventory.getAmount() < inventoryDTO.getDiscount()) {
            throw new IllegalArgumentException("Insufficient amount in inventory");
        }
        if (inventoryDTO.getDiscount() < 0) {
            throw new IllegalArgumentException("the amount to be deducted must be greater than zero");
        }

        inventory.setAmount(inventory.getAmount() - inventoryDTO.getDiscount());
        InventoryEntity updatedEntity = inventoryRepository.save(inventory);

        InventoryUpdatedEvent event = InventoryUpdatedEvent.builder()
                .productId(inventoryDTO.getId())
                .newQuantity(inventory.getAmount())
                .message("The inventory was updated successfully")
                .build();

        inventoryEventPublisher.publishInventoryUpdatedEvent(event);

        log.info("Inventory updated successfully. New quantity: {}", updatedEntity.getAmount());

        return inventoryMapper.toResponse(updatedEntity);
    }

}
