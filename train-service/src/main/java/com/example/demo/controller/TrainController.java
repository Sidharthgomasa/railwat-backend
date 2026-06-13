package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Train;
import com.example.demo.service.TrainService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/trains")
public class TrainController {

    @Autowired
    private TrainService service;

    private void validateAdmin(HttpServletRequest request) {
        String role = request.getHeader("X-User-Role");
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Only ADMIN can manage trains");
        }
    }

    // ✅ ADD TRAIN
    @PostMapping
    public Train addTrain(@RequestBody Train train,
                          HttpServletRequest request) {
        validateAdmin(request);
        return service.addTrain(train);
    }

    // ✅ VIEW ALL TRAINS
    @GetMapping
    public List<Train> getAllTrains() {
        return service.getAllTrains();
    }

    // ✅ SEARCH TRAINS
    @GetMapping("/search")
    public List<Train> search(
            @RequestParam String source,
            @RequestParam String destination) {
        return service.searchTrains(source, destination);
    }

    // ✅ ✅ ✅ ADD THIS (VERY IMPORTANT)
    @GetMapping("/{id}")
    public Train getTrainById(@PathVariable Long id) {

        return service.getTrainById(id);
    }
}