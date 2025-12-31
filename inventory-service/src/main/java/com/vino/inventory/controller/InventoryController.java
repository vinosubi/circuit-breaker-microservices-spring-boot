package com.vino.inventory.controller;

import com.vino.inventory.entity.InventoryEntity;
import com.vino.inventory.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryRepository inventoryRepository;

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryEntity> getStock(@PathVariable Long productId) {
        Optional<InventoryEntity> inventory = inventoryRepository.findById(productId);
        return inventory.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{productId}")
    public ResponseEntity<Void> deductStock(@PathVariable Long productId, @RequestParam Integer deduct) {
        Optional<InventoryEntity> optionalInventory = inventoryRepository.findById(productId);
        if (optionalInventory.isPresent()) {
            InventoryEntity inventory = optionalInventory.get();
            if (inventory.getStock() >= deduct) {
                inventory.setStock(inventory.getStock() - deduct);
                inventoryRepository.save(inventory);
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.badRequest().build();
            }
        }
        return ResponseEntity.notFound().build();
    }
}
