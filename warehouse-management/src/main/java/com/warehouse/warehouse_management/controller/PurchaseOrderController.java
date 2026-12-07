
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Product;
import com.warehouse.warehouse_management.entity.PurchaseOrder;
import com.warehouse.warehouse_management.entity.PurchaseOrderItem;
import com.warehouse.warehouse_management.entity.Supplier;
import com.warehouse.warehouse_management.entity.Warehouse;
import com.warehouse.warehouse_management.repository.ProductRepository;
import com.warehouse.warehouse_management.repository.PurchaseOrderItemRepository;
import com.warehouse.warehouse_management.repository.PurchaseOrderRepository;
import com.warehouse.warehouse_management.repository.SupplierRepository;
import com.warehouse.warehouse_management.repository.WarehouseRepository;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository itemRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public PurchaseOrderController(
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseOrderItemRepository itemRepository,
            SupplierRepository supplierRepository,
            WarehouseRepository warehouseRepository,
            ProductRepository productRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.itemRepository = itemRepository;
        this.supplierRepository = supplierRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll();
    }

    @GetMapping("/{id}/items")
    public List<PurchaseOrderItem> getOrderItems(@PathVariable Integer id) {
        requireOrder(id);
        return itemRepository
                .findByPurchaseOrder_PurchaseOrderId(id);
    }

    @PostMapping
    @Transactional
    public PurchaseOrder createPurchaseOrder(
            @RequestBody Map<String, Object> request) {

        PurchaseOrder order = new PurchaseOrder();
        applyOrderDetails(order, request);

        order.setTotalAmount(BigDecimal.ZERO);
        PurchaseOrder savedOrder = purchaseOrderRepository.save(order);

        saveItems(savedOrder, request);

        return purchaseOrderRepository.save(savedOrder);
    }

    @PutMapping("/{id}")
    @Transactional
    public PurchaseOrder updatePurchaseOrder(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> request) {

        PurchaseOrder order = requireOrder(id);
        applyOrderDetails(order, request);

        itemRepository.deleteByPurchaseOrder_PurchaseOrderId(id);
        order.setTotalAmount(BigDecimal.ZERO);

        saveItems(order, request);

        return purchaseOrderRepository.save(order);
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public PurchaseOrder updateStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> request) {

        PurchaseOrder order = requireOrder(id);
        Object value = request.get("status");

        if (!(value instanceof String)
                || ((String) value).trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Status is required");
        }

        String status = ((String) value).trim();

        if (!List.of("Pending", "Ordered", "Received", "Cancelled")
                .contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid purchase order status");
        }

        order.setStatus(status);
        return purchaseOrderRepository.save(order);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void deletePurchaseOrder(@PathVariable Integer id) {
        PurchaseOrder order = requireOrder(id);
        purchaseOrderRepository.delete(order);
    }

    private PurchaseOrder requireOrder(Integer id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Purchase order not found"));
    }

    private void applyOrderDetails(
            PurchaseOrder order, Map<String, Object> request) {

        Integer supplierId = positiveInteger(request, "supplierId");
        Integer warehouseId = positiveInteger(request, "warehouseId");

        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Supplier not found"));

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Warehouse not found"));

        order.setSupplier(supplier);
        order.setWarehouse(warehouse);
        order.setOrderDate(parseDate(request, "orderDate", true));
        order.setExpectedDate(parseDate(request, "expectedDate", false));

        Object statusValue = request.get("status");
        String status = statusValue instanceof String
                ? ((String) statusValue).trim() : "Pending";

        if (!List.of("Pending", "Ordered", "Received", "Cancelled")
                .contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid purchase order status");
        }

        order.setStatus(status);
    }

    private void saveItems(
            PurchaseOrder order, Map<String, Object> request) {

        Object itemsValue = request.get("items");

        if (!(itemsValue instanceof List<?> items) || items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Add at least one product to the purchase order");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<PurchaseOrderItem> newItems = new ArrayList<>();

        for (Object value : items) {
            if (!(value instanceof Map<?, ?> item)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Invalid order item");
            }

            Integer productId = positiveInteger(item, "productId");
            Integer quantity = positiveInteger(item, "quantity");
            BigDecimal unitPrice = positiveMoney(item.get("unitPrice"));

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found: " + productId));

            PurchaseOrderItem orderItem = new PurchaseOrderItem();
            orderItem.setPurchaseOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);

            newItems.add(orderItem);
            total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        }

        order.setTotalAmount(total);
        purchaseOrderRepository.save(order);
        itemRepository.saveAll(newItems);
    }

    private Integer positiveInteger(
            Map<?, ?> request, String fieldName) {

        Object value = request.get(fieldName);

        if (!(value instanceof Number number)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive whole number");
        }

        double numeric = number.doubleValue();

        if (!Double.isFinite(numeric)
                || numeric <= 0
                || numeric != Math.floor(numeric)
                || numeric > Integer.MAX_VALUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be a positive whole number");
        }

        return number.intValue();
    }

    private BigDecimal positiveMoney(Object value) {
        if (!(value instanceof Number number)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "unitPrice must be a positive number");
        }

        BigDecimal price;
        try {
            price = new BigDecimal(number.toString());
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid unitPrice");
        }

        if (price.compareTo(BigDecimal.ZERO) < 0
                || price.scale() > 2
                || price.precision() > 10) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "unitPrice must be non-negative and have at most two decimal places");
        }

        return price;
    }

    private LocalDate parseDate(
            Map<String, Object> request,
            String fieldName,
            boolean required) {

        Object value = request.get(fieldName);

        if (value == null || value.toString().isBlank()) {
            if (required) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, fieldName + " is required");
            }
            return null;
        }

        try {
            return LocalDate.parse(value.toString());
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must use YYYY-MM-DD format");
        }
    }
}
