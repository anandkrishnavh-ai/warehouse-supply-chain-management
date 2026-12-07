
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Supplier;
import com.warehouse.warehouse_management.repository.SupplierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierRepository supplierRepository;

    public SupplierController(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    // Get all suppliers
    @GetMapping
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    // Add a new supplier
    @PostMapping
    public ResponseEntity<?> addSupplier(@RequestBody Supplier supplier) {
        if (supplier.getSupplierName() == null
                || supplier.getSupplierName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Supplier name is required."));
        }

        supplier.setSupplierId(null);

        Supplier savedSupplier = supplierRepository.save(supplier);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedSupplier);
    }

    // Update an existing supplier
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSupplier(
            @PathVariable Integer id,
            @RequestBody Supplier updatedSupplier) {

        if (updatedSupplier.getSupplierName() == null
                || updatedSupplier.getSupplierName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Supplier name is required."));
        }

        return supplierRepository.findById(id)
                .<ResponseEntity<?>>map(existingSupplier -> {
                    existingSupplier.setSupplierName(
                            updatedSupplier.getSupplierName());
                    existingSupplier.setContactPerson(
                            updatedSupplier.getContactPerson());
                    existingSupplier.setEmail(updatedSupplier.getEmail());
                    existingSupplier.setPhone(updatedSupplier.getPhone());
                    existingSupplier.setAddress(updatedSupplier.getAddress());
                    existingSupplier.setStatus(updatedSupplier.getStatus());

                    return ResponseEntity.ok(
                            supplierRepository.save(existingSupplier));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Supplier not found.")));
    }

    // Delete a supplier
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSupplier(@PathVariable Integer id) {
        if (!supplierRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Supplier not found."));
        }

        try {
            supplierRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message",
                            "This supplier is referenced by existing records and cannot be deleted."
                    ));
        }
    }
}
