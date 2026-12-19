package com.demo.railway.service;

import com.demo.railway.model.*;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class RailwayStore {
    public final Map<String,String> users = new ConcurrentHashMap<>();
    public final List<Train> trains = new ArrayList<>();
    public final Map<String,Booking> bookings = new ConcurrentHashMap<>();
    public final AtomicLong bookingSequence = new AtomicLong(100001);

    public RailwayStore() {
        trains.add(new Train(1,"12727","Godavari Express","Hyderabad","Visakhapatnam","17:15","06:15",72,650));
        trains.add(new Train(2,"12728","Godavari Express","Visakhapatnam","Hyderabad","17:20","06:20",64,650));
        trains.add(new Train(3,"12759","Charminar Express","Chennai","Hyderabad","18:10","07:00",55,590));
        trains.add(new Train(4,"12760","Charminar Express","Hyderabad","Chennai","18:00","06:50",48,590));
        trains.add(new Train(5,"12603","Nizam Express","Hyderabad","Bengaluru","20:00","08:30",40,720));
        trains.add(new Train(6,"17016","Visakha Express","Bhubaneswar","Hyderabad","08:00","23:10",36,810));
        users.put("demo","demo123");
    }
}
