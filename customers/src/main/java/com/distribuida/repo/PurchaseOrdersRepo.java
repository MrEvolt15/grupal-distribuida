package com.distribuida.repo;

import com.distribuida.db.PurchaseOrder;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.transaction.annotation.Transactional;

@Repository
@Transactional
public interface PurchaseOrdersRepo extends JpaRepository<PurchaseOrder, Integer> {
}
