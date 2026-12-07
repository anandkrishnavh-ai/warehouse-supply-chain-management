

package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.PurchaseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface PurchaseOrderItemRepository
        extends JpaRepository<PurchaseOrderItem, Integer> {

    List<PurchaseOrderItem> findByPurchaseOrder_PurchaseOrderId(
            Integer purchaseOrderId);

    @Transactional
    void deleteByPurchaseOrder_PurchaseOrderId(
            Integer purchaseOrderId);
}
