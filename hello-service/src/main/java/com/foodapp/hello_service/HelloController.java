package com.foodapp.hello_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @Value("${hello.message:CONFIG NOT LOADED}")
    private String message;

    @GetMapping("/hello")
    public String hello() {
        return message;
    }
}
