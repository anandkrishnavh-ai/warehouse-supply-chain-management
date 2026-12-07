
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Warehouse;
import com.warehouse.warehouse_management.repository.WarehouseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseRepository warehouseRepository;

    public WarehouseController(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping
    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }

    @PostMapping
    public Warehouse createWarehouse(@RequestBody Warehouse warehouse) {
        warehouse.setWarehouseId(null);
        validateWarehouse(warehouse);
        return warehouseRepository.save(warehouse);
    }

    @PutMapping("/{id}")
    public Warehouse updateWarehouse(
            @PathVariable Integer id,
            @RequestBody Warehouse updatedWarehouse) {

        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Warehouse not found"));

        validateWarehouse(updatedWarehouse);

        warehouse.setWarehouseName(updatedWarehouse.getWarehouseName());
        warehouse.setLocation(updatedWarehouse.getLocation());
        warehouse.setCapacity(updatedWarehouse.getCapacity());
        warehouse.setStatus(updatedWarehouse.getStatus());

        return warehouseRepository.save(warehouse);
    }

    @DeleteMapping("/{id}")
    public void deleteWarehouse(@PathVariable Integer id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Warehouse not found"));

        try {
            warehouseRepository.delete(warehouse);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This warehouse is referenced by other records and cannot be deleted.",
                    ex);
        }
    }

    private void validateWarehouse(Warehouse warehouse) {
        if (warehouse.getWarehouseName() == null
                || warehouse.getWarehouseName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Warehouse name is required");
        }

        if (warehouse.getLocation() == null
                || warehouse.getLocation().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Warehouse location is required");
        }

        if (warehouse.getCapacity() == null || warehouse.getCapacity() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Capacity must be greater than zero");
        }

        if (warehouse.getStatus() == null
                || warehouse.getStatus().isBlank()) {
            warehouse.setStatus("Active");
        }
    }
}
