package com.example.demo.dto;

public class ClassAvailabilityResponse {

    private String classType;
    private Double price;
    private int availableSeats;

    
    public String getClassType() { 
    	return classType; }
    public void setClassType(String classType) { 
    	this.classType = classType; }

    public Double getPrice() { 
    	return price; }
    public void setPrice(Double price) {
    	this.price = price; }

    public int getAvailableSeats() {
    	return availableSeats; }
    public void setAvailableSeats(int availableSeats) { 
    	this.availableSeats = availableSeats; }
}