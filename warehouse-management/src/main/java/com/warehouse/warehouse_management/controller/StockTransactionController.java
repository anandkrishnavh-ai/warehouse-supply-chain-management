
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Inventory;
import com.warehouse.warehouse_management.entity.Product;
import com.warehouse.warehouse_management.entity.StockTransaction;
import com.warehouse.warehouse_management.entity.Warehouse;
import com.warehouse.warehouse_management.repository.InventoryRepository;
import com.warehouse.warehouse_management.repository.ProductRepository;
import com.warehouse.warehouse_management.repository.StockTransactionRepository;
import com.warehouse.warehouse_management.repository.WarehouseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock-movements")
public class StockTransactionController {

    private final StockTransactionRepository stockTransactionRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public StockTransactionController(
            StockTransactionRepository stockTransactionRepository,
            InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository) {
        this.stockTransactionRepository = stockTransactionRepository;
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping
    public List<StockTransaction> getAllStockMovements() {
        return stockTransactionRepository.findAll();
    }

    @PostMapping
    @Transactional
    public StockTransaction createStockMovement(
            @RequestBody Map<String, Object> request) {

        Integer productId = getPositiveId(request, "productId");
        Integer warehouseId = getPositiveId(request, "warehouseId");
        Integer quantity = getPositiveId(request, "quantity");

        Object typeValue = request.get("transactionType");
        if (!(typeValue instanceof String)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction type must be STOCK_IN or STOCK_OUT");
        }

        String type = ((String) typeValue).trim().toUpperCase();

        if (!type.equals("STOCK_IN") && !type.equals("STOCK_OUT")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction type must be STOCK_IN or STOCK_OUT");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Warehouse not found"));

        Inventory inventory = inventoryRepository
                .findByProduct_ProductIdAndWarehouse_WarehouseId(
                        productId, warehouseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inventory record not found for this product and warehouse. Add inventory first."));

        int currentQuantity = inventory.getQuantity();

        if (type.equals("STOCK_OUT") && quantity > currentQuantity) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient stock. Available quantity: " + currentQuantity);
        }

        if (type.equals("STOCK_IN")) {
            inventory.setQuantity(currentQuantity + quantity);
        } else {
            inventory.setQuantity(currentQuantity - quantity);
        }

        inventoryRepository.save(inventory);

        StockTransaction transaction = new StockTransaction();
        transaction.setProduct(product);
        transaction.setWarehouse(warehouse);
        transaction.setTransactionType(type);
        transaction.setQuantity(quantity);
        transaction.setTransactionDate(LocalDateTime.now());

        Object remarks = request.get("remarks");
        if (remarks instanceof String) {
            transaction.setRemarks(((String) remarks).trim());
        }

        return stockTransactionRepository.save(transaction);
    }

    private Integer getPositiveId(
            Map<String, Object> request, String fieldName) {

        Object value = request.get(fieldName);

        if (!(value instanceof Number)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive whole number");
        }

        Number number = (Number) value;
        double numericValue = number.doubleValue();

        if (!Double.isFinite(numericValue)
                || numericValue <= 0
                || numericValue != Math.floor(numericValue)
                || numericValue > Integer.MAX_VALUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive whole number");
        }

        return number.intValue();
    }
}
