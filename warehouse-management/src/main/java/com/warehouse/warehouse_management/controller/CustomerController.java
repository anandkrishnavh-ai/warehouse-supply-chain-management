
package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.Customer;
import com.warehouse.warehouse_management.repository.CustomerRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable Integer id) {
        return customerRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Customer not found")));
    }

    @PostMapping
    public ResponseEntity<?> createCustomer(@RequestBody Customer customer) {
        if (customer.getCustomerName() == null
                || customer.getCustomerName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer name is required"));
        }

        customer.setCustomerId(null);

        if (customer.getStatus() == null || customer.getStatus().isBlank()) {
            customer.setStatus("Active");
        }

        Customer savedCustomer = customerRepository.save(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable Integer id,
            @RequestBody Customer updatedCustomer) {

        if (updatedCustomer.getCustomerName() == null
                || updatedCustomer.getCustomerName().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer name is required"));
        }

        return customerRepository.findById(id)
                .<ResponseEntity<?>>map(existingCustomer -> {
                    existingCustomer.setCustomerName(
                            updatedCustomer.getCustomerName().trim());
                    existingCustomer.setEmail(updatedCustomer.getEmail());
                    existingCustomer.setPhone(updatedCustomer.getPhone());
                    existingCustomer.setAddress(updatedCustomer.getAddress());

                    if (updatedCustomer.getStatus() != null
                            && !updatedCustomer.getStatus().isBlank()) {
                        existingCustomer.setStatus(updatedCustomer.getStatus());
                    }

                    return ResponseEntity.ok(
                            customerRepository.save(existingCustomer));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Customer not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable Integer id) {
        if (!customerRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Customer not found"));
        }

        try {
            customerRepository.deleteById(id);
            customerRepository.flush();
            return ResponseEntity.noContent().build();
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message",
                            "This customer is linked to existing sales orders and cannot be deleted."
                    ));
        }
    }
}
