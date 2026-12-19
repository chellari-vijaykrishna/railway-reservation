package com.demo.railway.model;

public class Passenger {
    public String name, gender, berth;
    public int age;
    public Passenger() {}
    public Passenger(String name, int age, String gender, String berth) {
        this.name=name; this.age=age; this.gender=gender; this.berth=berth;
    }
}
