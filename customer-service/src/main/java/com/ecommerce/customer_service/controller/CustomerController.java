package com.ecommerce.customer_service.controller;


import com.ecommerce.customer_service.model.Customer;
import com.ecommerce.customer_service.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService service;

    @PostMapping
    public Customer create(@RequestBody Customer customer) {
        return service.create(customer);
    }

    @GetMapping
    public List<Customer> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Customer getById(@PathVariable String id) {
        return service.getById(id);
    }


    @GetMapping("/email")
    public Customer getByEmail(
            @RequestParam String email,
            @RequestHeader(value = "X-Internal-Call", required = false) String internal
    ) {
        if (!"true".equals(internal)) {
            throw new RuntimeException("Forbidden - Internal API only");
        }

        return service.getByEmail(email);
    }
}