package com.ar.first_ai_app.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class PolicyRagService {

    @Value("classpath:company-policy.txt")
    private Resource policyResource;

    public String getPolicyContext(){
        try {
            return policyResource.getContentAsString(StandardCharsets.UTF_8);
        }catch (Exception e){
            throw new RuntimeException("Could not read company-policy.txt");
        }
    }
}
