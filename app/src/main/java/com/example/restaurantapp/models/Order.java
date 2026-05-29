package com.example.restaurantapp.models;

public class Order {
    private String orderId;
    private String customerName;
    private String status;
    private double totalAmount;

    public Order() {
    }

    public Order(String customerName, String status, double totalAmount) {
        this.customerName = customerName;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
}