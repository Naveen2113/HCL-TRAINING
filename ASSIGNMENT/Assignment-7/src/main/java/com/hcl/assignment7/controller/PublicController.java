package com.hcl.assignment7.controller;

import com.hcl.assignment7.dto.ApiMessageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    @GetMapping("/hello")
    public ResponseEntity<ApiMessageResponse> hello() {
        return ResponseEntity.ok(
                ApiMessageResponse.of("Hello! This is a public endpoint accessible without authentication.")
        );
    }
}
