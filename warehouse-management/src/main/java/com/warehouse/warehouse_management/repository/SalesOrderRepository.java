
package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesOrderRepository
        extends JpaRepository<SalesOrder, Integer> {
}
