package com.project.customerservice.dto;

import java.util.List;

public class ConfirmTiketConsentDTO {
	
	private String movieName;
	private String date;
	private String time;
	private String language;
	private int noofSeats;
	private List<String> seats;
	private double ticketPrice;
	//private double convenienceFee;
	private String theatreName;
	private int screenNo;
	private String customername;
	public String getMovieName() {
		return movieName;
	}
	public void setMovieName(String movieName) {
		this.movieName = movieName;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public int getNoofSeats() {
		return noofSeats;
	}
	public void setNoofSeats(int noofSeats) {
		this.noofSeats = noofSeats;
	}
	public List<String> getSeats() {
		return seats;
	}
	public void setSeats(List<String> seats) {
		this.seats = seats;
	}
	public double getTicketPrice() {
		return ticketPrice;
	}
	public void setTicketPrice(double ticketPrice) {
		this.ticketPrice = ticketPrice;
	}
	public String getTheatreName() {
		return theatreName;
	}
	public void setTheatreName(String theatreName) {
		this.theatreName = theatreName;
	}
	public int getScreenNo() {
		return screenNo;
	}
	public void setScreenNo(int screenNo) {
		this.screenNo = screenNo;
	}
	public String getCustomername() {
		return customername;
	}
	public void setCustomername(String customername) {
		this.customername = customername;
	}
	public ConfirmTiketConsentDTO(String movieName, String date, String time, String language, int noofSeats,
			List<String> seats, double ticketPrice, String theatreName, int screenNo, String customername) {
		super();
		this.movieName = movieName;
		this.date = date;
		this.time = time;
		this.language = language;
		this.noofSeats = noofSeats;
		this.seats = seats;
		this.ticketPrice = ticketPrice;
		this.theatreName = theatreName;
		this.screenNo = screenNo;
		this.customername = customername;
	}
	public ConfirmTiketConsentDTO() {
		super();
	}
	
	
	
	

}
