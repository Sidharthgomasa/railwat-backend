package com.example.demo.dto;

import java.util.List;

import com.example.demo.entity.Passenger;
import com.example.demo.entity.Reservation;

public class BookingRequest {

    private Reservation reservation;
    private List<Passenger> passengers;

    public Reservation getReservation() {
        return reservation;
    }
    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }
    public List<Passenger> getPassengers() {
        return passengers;
    }
    public void setPassengers(List<Passenger> passengers) {
        this.passengers = passengers;
    }
}