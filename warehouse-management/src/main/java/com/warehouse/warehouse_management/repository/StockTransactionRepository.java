
package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockTransactionRepository
        extends JpaRepository<StockTransaction, Integer> {
}
