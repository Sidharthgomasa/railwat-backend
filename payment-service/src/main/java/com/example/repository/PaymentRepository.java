package com.example.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.entity.PaymentTransaction;

public interface PaymentRepository
        extends JpaRepository<PaymentTransaction, Long> {

    List<PaymentTransaction> findByUserId(Long userId);

    PaymentTransaction findByPnr(String pnr);
}