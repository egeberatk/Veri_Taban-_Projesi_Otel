package com.otel.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
    @RestController 
public class TestController {
    @GetMapping("/api/test")
    public String deneme(){
        return "Otel rezervasyon sistemi calisiyor";
    }
}
