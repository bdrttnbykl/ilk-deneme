package com.halisaha.model;

import jakarta.persistence.Entity;

@Entity
public class Customer extends User {

    private String phoneNumber;

    public Customer() {
        super();
    }

    public Customer(String name, String email, String password) {
        super(name, email, password);
    }

    public Customer(String name, String email, String password, String phoneNumber) {
        super(name, email, password);
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
