package com.ecommerce.customer_service.service;


import com.ecommerce.customer_service.model.Customer;
import com.ecommerce.customer_service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.dao.DuplicateKeyException;


import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final BCryptPasswordEncoder passwordEncoder; 

    public Customer create(Customer customer) {

        try {
            customer.setPassword(passwordEncoder.encode(customer.getPassword()));
            return repository.save(customer);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email already exists"
            );
        }
    }

    public List<Customer> getAll() {
        return repository.findAll();
    }

    public Customer getById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    public Customer getByEmail(String email) {
    return repository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found"
            ));
}
    
}