package com.example.grocery.dto;

import com.example.grocery.entity.GroceryItem;
import com.example.grocery.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class OrderResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private List<GroceryItem> groceryItems;
    private LocalDate orderDate;
    private BigDecimal totalPrice;

    public static OrderResponse from(Order order) {
        OrderResponse r = new OrderResponse();
        r.id = order.getId();
        r.customerId = order.getCustomer().getId();
        r.customerName = order.getCustomer().getName();
        r.groceryItems = List.copyOf(order.getItems());
        r.orderDate = order.getOrderDate();
        r.totalPrice = order.getTotalPrice();
        return r;
    }

    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public List<GroceryItem> getGroceryItems() { return groceryItems; }
    public LocalDate getOrderDate() { return orderDate; }
    public BigDecimal getTotalPrice() { return totalPrice; }
}
