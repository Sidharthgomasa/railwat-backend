package com.example.demo.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.client.TrainClient;
import com.example.demo.dto.SearchResponse;
import com.example.demo.entity.Reservation;
import com.example.demo.service.ReservationService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    @Autowired
    private ReservationService service;
    @Autowired
    private TrainClient trainClient;

   
    private void validatePassenger(HttpServletRequest request) {
        String role = request.getHeader("X-User-Role");
        if (!"PASSENGER".equals(role)) {
            throw new RuntimeException("Only PASSENGERS can book tickets");
        }
    }

    
    @PostMapping("/book")
    public Map<String, Object> book(@RequestBody Map<String, Object> request) {

        Map<String, Object> reservation = (Map<String, Object>) request.get("reservation");
        List<Map<String, Object>> passengers = (List<Map<String, Object>>) request.get("passengers");

        String trainId = (String) reservation.get("trainId");
        String travelClass = (String) reservation.get("travelClass"); // ✅ AC / Sleeper

        int seats = passengers.size();

        // ✅ CALL TRAIN SERVICE USING FEIGN
        Map<String, Object> train = trainClient.getTrain(trainId);

        int pricePerSeat = 0;

        if ("AC".equalsIgnoreCase(travelClass)) {
            pricePerSeat = (int) train.get("acPrice");
        } else {
            pricePerSeat = (int) train.get("sleeperPrice");
        }

        int totalAmount = seats * pricePerSeat;

        String pnr = "PNR" + System.currentTimeMillis();

        Map<String, Object> response = new HashMap<>();
        response.put("pnr", pnr);
        response.put("totalAmount", totalAmount);
        response.put("pricePerSeat", pricePerSeat);
        response.put("seatsBooked", seats);

        return response;
    }
    @GetMapping("/pnr/{pnr}")
    public Reservation getBookingByPnr(@PathVariable String pnr) {
        return service.getReservationByPnr(pnr);
    }

    @GetMapping("/mybookings")
    public List<Reservation> myBookings() {
        return service.getMyBookings();
    }

    
    @DeleteMapping("/cancel/{pnr}")
    public String cancel(@PathVariable String pnr) {
        return service.cancelTicket(pnr);
    }

    @GetMapping("/confirm/{pnr}")
    public String confirm(@PathVariable String pnr) {
        service.confirmReservation(pnr);
        return "Reservation confirmed";
    }

    
    @GetMapping("/search")
    public List<SearchResponse> searchTrains(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String date) {

        return service.searchTrains(
                source,
                destination,
                LocalDate.parse(date)
        );
    }
}