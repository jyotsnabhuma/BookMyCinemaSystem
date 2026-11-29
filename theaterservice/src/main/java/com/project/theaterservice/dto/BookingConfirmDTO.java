package com.project.theaterservice.dto;

import java.util.List;

public class BookingConfirmDTO {
	
	private long showid;
	private long customerid;
	private List<String> seats;
	 private boolean paymentSuccess;
	      
	    public boolean isPaymentSuccess() {
			return paymentSuccess;
		}

		public void setPaymentSuccess(boolean paymentSuccess) {
			this.paymentSuccess = paymentSuccess;
		}
	public long getShowid() {
		return showid;
	}
	public void setShowid(long showid) {
		this.showid = showid;
	}
	public long getCustomerid() {
		return customerid;
	}
	public void setCustomerid(long customerid) {
		this.customerid = customerid;
	}
	public List<String> getSeats() {
		return seats;
	}
	public void setSeats(List<String> seats) {
		this.seats = seats;
	}

}
