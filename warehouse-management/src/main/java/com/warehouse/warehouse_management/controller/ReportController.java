
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Inventory;
import com.warehouse.warehouse_management.entity.Product;
import com.warehouse.warehouse_management.repository.ProductRepository;
import com.warehouse.warehouse_management.repository.InventoryRepository;
import com.warehouse.warehouse_management.repository.PurchaseOrderRepository;
import com.warehouse.warehouse_management.repository.SalesOrderRepository;
import com.warehouse.warehouse_management.repository.CustomerRepository;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final CustomerRepository customerRepository;

    public ReportController(
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            SalesOrderRepository salesOrderRepository,
            CustomerRepository customerRepository) {

        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {

        Map<String, Object> report = new LinkedHashMap<>();

        var products = productRepository.findAll();
        var inventoryRecords = inventoryRepository.findAll();
        var purchases = purchaseOrderRepository.findAll();
        var sales = salesOrderRepository.findAll();

        report.put("totalProducts", productRepository.count());
        report.put("totalCustomers", customerRepository.count());

        long totalStock = inventoryRecords.stream()
                .mapToLong(inventory ->
                        inventory.getQuantity() == null
                                ? 0 : inventory.getQuantity())
                .sum();

        report.put("totalStock", totalStock);

        // Add stock from all warehouses for each product.
        Map<Integer, Long> stockByProduct = new HashMap<>();

        for (Inventory inventory : inventoryRecords) {
            if (inventory.getProduct() != null) {
                Integer productId =
                        inventory.getProduct().getProductId();

                long quantity = inventory.getQuantity() == null
                        ? 0 : inventory.getQuantity();

                stockByProduct.merge(
                        productId, quantity, Long::sum);
            }
        }

        // Find products whose combined stock needs restocking.
        List<Map<String, Object>> lowStockProducts =
                new ArrayList<>();

        for (Product product : products) {
            long quantity = stockByProduct.getOrDefault(
                    product.getProductId(), 0L);

            int reorderLevel = product.getReorderLevel() == null
                    ? 10 : product.getReorderLevel();

            if (quantity <= reorderLevel) {
                Map<String, Object> item =
                        new LinkedHashMap<>();

                item.put("productId", product.getProductId());
                item.put("productName", product.getProductName());
                item.put("totalStock", quantity);
                item.put("reorderLevel", reorderLevel);

                lowStockProducts.add(item);
            }
        }

        report.put("lowStockProductsCount",
                lowStockProducts.size());
        report.put("lowStockProducts", lowStockProducts);

        // Purchase order statistics.
        report.put("totalPurchaseOrders", purchases.size());

        report.put("pendingPurchaseOrders", purchases.stream()
                .filter(order ->
                        "Pending".equalsIgnoreCase(order.getStatus()))
                .count());

        report.put("completedPurchaseOrders", purchases.stream()
                .filter(order ->
                        "Completed".equalsIgnoreCase(order.getStatus()))
                .count());

        report.put("totalPurchaseValue", purchases.stream()
                .map(order -> order.getTotalAmount() == null
                        ? BigDecimal.ZERO : order.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // Sales order statistics.
        report.put("totalSalesOrders", sales.size());

        report.put("pendingSalesOrders", sales.stream()
                .filter(order ->
                        "Pending".equalsIgnoreCase(order.getStatus()))
                .count());

        report.put("completedSalesOrders", sales.stream()
                .filter(order ->
                        "Completed".equalsIgnoreCase(order.getStatus()))
                .count());

        report.put("totalSalesValue", sales.stream()
                .map(order -> order.getTotalAmount() == null
                        ? BigDecimal.ZERO : order.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return report;
    }
}
