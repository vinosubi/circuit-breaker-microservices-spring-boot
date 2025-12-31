package com.vino.inventory.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class InventoryEntity {
    @Id
    private Long productId;
    private Integer stock;
}
