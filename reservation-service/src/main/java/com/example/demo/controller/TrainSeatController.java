package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.SeatUpdateRequest;
import com.example.demo.service.ReservationService;

@RestController
@RequestMapping("/trains")
public class TrainSeatController {

    @Autowired
    private ReservationService reservationService; 

    @PostMapping("/seatupdate")
    public String updateSeats(@RequestBody SeatUpdateRequest request) {
        return reservationService.updateSeatAvailability(request);
    }
}