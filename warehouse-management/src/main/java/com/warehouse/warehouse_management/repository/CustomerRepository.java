
package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
        extends JpaRepository<Customer, Integer> {
}
