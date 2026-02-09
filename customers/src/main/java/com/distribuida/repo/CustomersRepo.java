package com.distribuida.repo;

import com.distribuida.db.Customers;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

@Repository
public interface CustomersRepo extends JpaRepository<Customers, Integer> {
}
