
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Customer;
import com.warehouse.warehouse_management.entity.Product;
import com.warehouse.warehouse_management.entity.SalesOrder;
import com.warehouse.warehouse_management.entity.SalesOrderItem;
import com.warehouse.warehouse_management.entity.Warehouse;
import com.warehouse.warehouse_management.repository.CustomerRepository;
import com.warehouse.warehouse_management.repository.ProductRepository;
import com.warehouse.warehouse_management.repository.SalesOrderItemRepository;
import com.warehouse.warehouse_management.repository.SalesOrderRepository;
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
@RequestMapping("/api/sales-orders")
public class SalesOrderController {

    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderItemRepository itemRepository;
    private final CustomerRepository customerRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public SalesOrderController(
            SalesOrderRepository salesOrderRepository,
            SalesOrderItemRepository itemRepository,
            CustomerRepository customerRepository,
            WarehouseRepository warehouseRepository,
            ProductRepository productRepository) {
        this.salesOrderRepository = salesOrderRepository;
        this.itemRepository = itemRepository;
        this.customerRepository = customerRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<SalesOrder> getAllSalesOrders() {
        return salesOrderRepository.findAll();
    }

    @GetMapping("/{id}/items")
    public List<SalesOrderItem> getOrderItems(@PathVariable Integer id) {
        requireOrder(id);
        return itemRepository.findBySalesOrder_SalesOrderId(id);
    }

    @PostMapping
    @Transactional
    public SalesOrder createSalesOrder(
            @RequestBody Map<String, Object> request) {
        SalesOrder order = new SalesOrder();
        applyOrderDetails(order, request);
        order.setTotalAmount(BigDecimal.ZERO);

        SalesOrder savedOrder = salesOrderRepository.save(order);
        saveItems(savedOrder, request);
        return salesOrderRepository.save(savedOrder);
    }

    @PutMapping("/{id}")
    @Transactional
    public SalesOrder updateSalesOrder(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> request) {
        SalesOrder order = requireOrder(id);
        applyOrderDetails(order, request);

        itemRepository.deleteBySalesOrder_SalesOrderId(id);
        order.setTotalAmount(BigDecimal.ZERO);
        saveItems(order, request);

        return salesOrderRepository.save(order);
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public SalesOrder updateStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> request) {
        SalesOrder order = requireOrder(id);
        Object value = request.get("status");

        if (!(value instanceof String)
                || ((String) value).trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Status is required");
        }

        String status = ((String) value).trim();
        if (!List.of("Pending", "Ordered", "Shipped",
                "Delivered", "Cancelled").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid sales order status");
        }

        order.setStatus(status);
        return salesOrderRepository.save(order);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public void deleteSalesOrder(@PathVariable Integer id) {
        SalesOrder order = requireOrder(id);
        itemRepository.deleteBySalesOrder_SalesOrderId(id);
        salesOrderRepository.delete(order);
    }

    private SalesOrder requireOrder(Integer id) {
        return salesOrderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sales order not found"));
    }

    private void applyOrderDetails(
            SalesOrder order, Map<String, Object> request) {
        Integer customerId = positiveInteger(request, "customerId");
        Integer warehouseId = positiveInteger(request, "warehouseId");

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Warehouse not found"));

        order.setCustomer(customer);
        order.setWarehouse(warehouse);
        order.setOrderDate(parseDate(request, "orderDate"));

        Object statusValue = request.get("status");
        String status = statusValue instanceof String
                ? ((String) statusValue).trim() : "Pending";

        if (!List.of("Pending", "Ordered", "Shipped",
                "Delivered", "Cancelled").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid sales order status");
        }

        order.setStatus(status);
    }

    private void saveItems(
            SalesOrder order, Map<String, Object> request) {
        Object itemsValue = request.get("items");

        if (!(itemsValue instanceof List<?> items) || items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Add at least one product to the sales order");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<SalesOrderItem> newItems = new ArrayList<>();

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
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + productId));

            SalesOrderItem orderItem = new SalesOrderItem();
            orderItem.setSalesOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);
            newItems.add(orderItem);

            total = total.add(
                    unitPrice.multiply(BigDecimal.valueOf(quantity)));
        }

        order.setTotalAmount(total);
        salesOrderRepository.save(order);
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
                    "unitPrice must be a non-negative number");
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
                    "unitPrice must be non-negative with at most two decimal places");
        }

        return price;
    }

    private LocalDate parseDate(
            Map<String, Object> request, String fieldName) {
        Object value = request.get(fieldName);

        if (value == null || value.toString().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required");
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
