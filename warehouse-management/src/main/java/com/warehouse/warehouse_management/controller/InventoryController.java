
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Inventory;
import com.warehouse.warehouse_management.entity.Product;
import com.warehouse.warehouse_management.entity.Warehouse;
import com.warehouse.warehouse_management.repository.InventoryRepository;
import com.warehouse.warehouse_management.repository.ProductRepository;
import com.warehouse.warehouse_management.repository.WarehouseRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public InventoryController(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Inventory createInventory(@RequestBody Inventory inventory) {

        inventory.setInventoryId(null);
        validateInventory(inventory);

        boolean alreadyExists = inventoryRepository.findAll().stream()
                .anyMatch(item ->
                        item.getProduct().getProductId()
                                .equals(inventory.getProduct().getProductId())
                                && item.getWarehouse().getWarehouseId()
                                .equals(inventory.getWarehouse().getWarehouseId()));

        if (alreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This product already has an inventory record for that warehouse");
        }

        return inventoryRepository.save(inventory);
    }

    @PutMapping("/{id}")
    public Inventory updateInventory(
            @PathVariable Integer id,
            @RequestBody Inventory updatedInventory) {

        Inventory existingInventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Inventory record not found"));

        validateInventory(updatedInventory);

        existingInventory.setProduct(updatedInventory.getProduct());
        existingInventory.setWarehouse(updatedInventory.getWarehouse());
        existingInventory.setQuantity(updatedInventory.getQuantity());

        return inventoryRepository.save(existingInventory);
    }

    private void validateInventory(Inventory inventory) {

        if (inventory.getProduct() == null
                || inventory.getProduct().getProductId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Product ID is required");
        }

        if (inventory.getWarehouse() == null
                || inventory.getWarehouse().getWarehouseId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Warehouse ID is required");
        }

        if (inventory.getQuantity() == null || inventory.getQuantity() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be zero or greater");
        }

        Integer productId = inventory.getProduct().getProductId();
        Integer warehouseId = inventory.getWarehouse().getWarehouseId();

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid product ID"));

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid warehouse ID"));

        inventory.setProduct(product);
        inventory.setWarehouse(warehouse);
    }
}
