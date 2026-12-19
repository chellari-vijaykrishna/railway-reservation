package com.demo.railway.model;

public class Train {
    public long id;
    public String number, name, from, to, departure, arrival;
    public int seats;
    public double fare;

    public Train(long id, String number, String name, String from, String to,
                 String departure, String arrival, int seats, double fare) {
        this.id=id; this.number=number; this.name=name; this.from=from; this.to=to;
        this.departure=departure; this.arrival=arrival; this.seats=seats; this.fare=fare;
    }
}
