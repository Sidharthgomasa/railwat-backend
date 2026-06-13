package com.example.demo.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// ✅ ADD contextId (VERY IMPORTANT FIX)
@FeignClient(
    name = "train-service", 
    contextId = "trainClient"
)
public interface TrainClient {

    @GetMapping("/trains/{id}")
    Map<String, Object> getTrain(@PathVariable("id") String id);
}
