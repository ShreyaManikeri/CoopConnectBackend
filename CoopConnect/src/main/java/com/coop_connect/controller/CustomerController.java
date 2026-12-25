package com.coop_connect.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coop_connect.dtos.CustomerRegisterRequest;
import com.coop_connect.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

//public class CustomerController {
//
//}

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(
            @RequestBody @Valid CustomerRegisterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.registerCustomer(request));
    }
}