package com.example.demo.dto;

public class FareResponse {

    private String classType;
    private Double price;

    public String getClassType() { 
    	return classType; }
    public void setClassType(String classType) {
    	this.classType = classType; }

    public Double getPrice() {
    	return price; }
    public void setPrice(Double price) { 
    	this.price = price; }
}