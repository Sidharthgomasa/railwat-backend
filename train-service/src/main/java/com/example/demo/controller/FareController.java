package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Fare;
import com.example.demo.service.FareService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/fares")
public class FareController {

    @Autowired
    private FareService fareService;

    private void validateAdmin(HttpServletRequest request) {
        String role = request.getHeader("X-User-Role");
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Only ADMIN can manage fares");
        }
    }

    
    @PostMapping
    public Fare addFare(@RequestBody Fare fare,
                        HttpServletRequest request) {
        validateAdmin(request);
        return fareService.addFare(fare);
    }

    
    @PutMapping("/{fareId}")
    public Fare updateFare(@PathVariable Long fareId,
                            @RequestBody Fare fare,
                            HttpServletRequest request) {
        validateAdmin(request);
        return fareService.updateFare(fareId, fare);
    }

    
    @GetMapping("/train/{trainId}")
    public List<Fare> getFaresByTrain(@PathVariable Long trainId) {
        return fareService.getFaresByTrain(trainId);
    }
}