package com.example.demo.dto;

import java.util.List;

public class SearchResponse {

    private Long trainId;
    private String trainName;
    private String departureTime;
    private String arrivalTime;

    private List<ClassAvailabilityResponse> classes;

	public Long getTrainId() {
		return trainId;
	}

	public void setTrainId(Long trainId) {
		this.trainId = trainId;
	}

	public String getTrainName() {
		return trainName;
	}

	public void setTrainName(String trainName) {
		this.trainName = trainName;
	}

	public String getDepartureTime() {
		return departureTime;
	}

	public void setDepartureTime(String departureTime) {
		this.departureTime = departureTime;
	}

	public String getArrivalTime() {
		return arrivalTime;
	}

	public void setArrivalTime(String arrivalTime) {
		this.arrivalTime = arrivalTime;
	}

	public List<ClassAvailabilityResponse> getClasses() {
		return classes;
	}

	public void setClasses(List<ClassAvailabilityResponse> classes) {
		this.classes = classes;
	}

  
}
