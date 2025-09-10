package com.halisaha.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class ReservationSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate slotDate;
    private LocalTime startTime;
    private LocalTime endTime;

    private BigDecimal basePrice;
    private BigDecimal lightingPrice;
    private BigDecimal totalPrice;

    private boolean isBooked;

    @ManyToOne
    @JoinColumn(name = "booked_by")
    private Customer bookedBy;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private BusinessOwner owner;

    // --- Constructors ---

    public ReservationSlot() {
    }

    public ReservationSlot(LocalDate slotDate, LocalTime startTime, LocalTime endTime,
                           BigDecimal basePrice, BigDecimal lightingPrice, BigDecimal totalPrice,
                           boolean isBooked, Customer bookedBy, BusinessOwner owner) {
        this.slotDate = slotDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.basePrice = basePrice;
        this.lightingPrice = lightingPrice;
        this.totalPrice = totalPrice;
        this.isBooked = isBooked;
        this.bookedBy = bookedBy;
        this.owner = owner;
    }

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public LocalDate getSlotDate() {
        return slotDate;
    }

    public void setSlotDate(LocalDate slotDate) {
        this.slotDate = slotDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getLightingPrice() {
        return lightingPrice;
    }

    public void setLightingPrice(BigDecimal lightingPrice) {
        this.lightingPrice = lightingPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    public Customer getBookedBy() {
        return bookedBy;
    }

    public void setBookedBy(Customer bookedBy) {
        this.bookedBy = bookedBy;
    }

    public BusinessOwner getOwner() {
        return owner;
    }

    public void setOwner(BusinessOwner owner) {
        this.owner = owner;
    }
}
