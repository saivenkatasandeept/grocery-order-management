package com.example.grocery.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class OrderRequest {

    @NotNull(message = "customerId is required")
    private Long customerId;

    @NotEmpty(message = "At least one grocery item id is required")
    private List<@NotNull(message = "groceryItemIds cannot contain null") Long> groceryItemIds;

    /** Optional. Defaults to today's date when omitted. */
    private LocalDate orderDate;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public List<Long> getGroceryItemIds() { return groceryItemIds; }
    public void setGroceryItemIds(List<Long> groceryItemIds) { this.groceryItemIds = groceryItemIds; }
    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }
}
