package com.example.demo.dto;

public class BookingResponse {

    private String pnr;
    private String status;

    public BookingResponse(String pnr, String status) {
        this.pnr = pnr;
        this.status = status;
    }

    public String getPnr() {
        return pnr;
    }

    public String getStatus() {
        return status;
    }
}