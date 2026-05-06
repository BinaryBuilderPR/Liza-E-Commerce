package com.ecommerce.order_service.client;


import com.ecommerce.order_service.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "customer-service", url = "http://localhost:8082")
public interface CustomerClient {

    @GetMapping("/customers/{id}")
    CustomerResponse getCustomer(@PathVariable String id);

    @GetMapping("/customers/email")
    CustomerResponse getByEmail(
            @RequestParam("email") String email,
            @RequestHeader("X-Internal-Call") String internal
    );
}



