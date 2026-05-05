package com.ecommerce.auth_service.client;

import com.ecommerce.auth_service.dto.CustomerResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "customer-service", url = "http://localhost:8082")
public interface CustomerClient {

        @GetMapping("/customers/email")
        CustomerResponse getByEmail(
                @RequestParam("email") String email,
                @RequestHeader("X-Internal-Call") String internal
        );

}