package com.ar.first_ai_app.controller;

import com.ar.first_ai_app.test.RestClientTest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private final RestClientTest restClientTest;

    public TestController(RestClientTest restClientTest) {
        this.restClientTest = restClientTest;
    }

    @GetMapping("/api/test/post")
    public String getPost() {
        return restClientTest.getPost();
    }
}