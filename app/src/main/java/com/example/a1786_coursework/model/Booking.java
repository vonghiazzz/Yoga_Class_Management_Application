package com.example.a1786_coursework.model;
public class Booking {
    private String id;
    private String name;
    private String phone;
    private String customerId;
    private String yogaClassId;
    private String bookingDate;
    private boolean status;
    private float discountedPrice;
    public float getDiscountedPrice() {
        return discountedPrice;
    }
    public void setDiscountedPrice(float discountedPrice) {
        this.discountedPrice = discountedPrice;
    }
    public Booking(){}
    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    public String getCustomerId() {
        return customerId;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    public String getYogaClassId() {
        return yogaClassId;
    }
    public void setYogaClassId(String yogaClassId) {
        this.yogaClassId = yogaClassId;
    }

    public String getId() { return id;}
    public String getBookingDate() {
        return bookingDate;
    }
    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }
    public boolean isStatus() {
        return status;
    }
    public void setStatus(boolean status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return id;
    }
}
