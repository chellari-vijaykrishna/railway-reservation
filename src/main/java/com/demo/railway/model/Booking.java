package com.demo.railway.model;

import java.time.LocalDate;
import java.util.List;

public class Booking {
    public String pnr, username, trainName, trainNumber, from, to, travelClass, paymentMethod, status;
    public LocalDate journeyDate;
    public double amount;
    public List<Passenger> passengers;
}
