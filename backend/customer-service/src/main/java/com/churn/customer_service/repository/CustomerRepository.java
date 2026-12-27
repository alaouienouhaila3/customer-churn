package com.churn.customer_service.repository;

import com.churn.customer_service.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA Repository.
 * Automatically provides findAll(), findById(), save(), deleteById(), and count()
 * against PostgreSQL with zero boilerplate SQL.
 */
public interface CustomerRepository extends JpaRepository<Customer, String> {
}