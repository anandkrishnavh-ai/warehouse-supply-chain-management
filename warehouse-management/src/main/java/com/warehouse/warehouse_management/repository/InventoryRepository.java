
package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {

    Optional<Inventory> findByProduct_ProductIdAndWarehouse_WarehouseId(
            Integer productId,
            Integer warehouseId
    );
}
