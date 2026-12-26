package com.ar.first_ai_app.test;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestClientTest {

    private final RestClient restClient;


    public RestClientTest(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://jsonplaceholder.typicode.com")
                .build();
    }

    public String getPost(){
        return restClient.get()
                .uri("/posts/1")
                .retrieve()
                .body(String.class);
    }
}
