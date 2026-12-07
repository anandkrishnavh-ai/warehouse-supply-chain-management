
package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.SalesOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SalesOrderItemRepository
        extends JpaRepository<SalesOrderItem, Integer> {

    List<SalesOrderItem> findBySalesOrder_SalesOrderId(
            Integer salesOrderId);

    @Transactional
    void deleteBySalesOrder_SalesOrderId(
            Integer salesOrderId);
}
