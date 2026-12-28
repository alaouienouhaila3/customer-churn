package com.churn.customer_service.controller;

import com.churn.customer_service.model.Customer;
import com.churn.customer_service.repository.CustomerRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST API Controller for Customer Management.
 * Exposed via API Gateway at: http://localhost:8080/api/customers
 */
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "CRUD endpoints for Telecom customer profiles")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping
    @Operation(summary = "List all customers", description = "Returns all customers stored in PostgreSQL")
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a customer by ID", description = "Fetches a single customer profile by customerId")
    public ResponseEntity<Customer> getCustomerById(@PathVariable String id) {
        return customerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new customer", description = "Adds a customer profile (auto-generates ID if omitted)")
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        if (customer.getCustomerId() == null || customer.getCustomerId().isBlank()) {
            customer.setCustomerId("CUST-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        }
        Customer saved = customerRepository.save(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing customer", description = "Updates contract, charges, or services for simulation")
    public ResponseEntity<Customer> updateCustomer(@PathVariable String id, @RequestBody Customer updated) {
        return customerRepository.findById(id)
                .map(existing -> {
                    updated.setCustomerId(id);
                    return ResponseEntity.ok(customerRepository.save(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer")
    public ResponseEntity<Void> deleteCustomer(@PathVariable String id) {
        if (!customerRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        customerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}