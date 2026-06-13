package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Fare;

public interface FareRepository extends JpaRepository<Fare, Long> {

    List<Fare> findByTrainId(Long trainId);
}