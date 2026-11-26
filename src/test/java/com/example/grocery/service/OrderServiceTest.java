package com.example.grocery.service;

import com.example.grocery.dto.OrderRequest;
import com.example.grocery.dto.OrderResponse;
import com.example.grocery.entity.Customer;
import com.example.grocery.entity.GroceryItem;
import com.example.grocery.entity.Order;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.repository.CustomerRepository;
import com.example.grocery.repository.GroceryItemRepository;
import com.example.grocery.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private GroceryItemRepository groceryItemRepository;
    @InjectMocks
    private OrderService orderService;

    @Test
    void create_computesTotalPrice() {
        Customer customer = new Customer("Asha", "asha@example.com", "addr", "9876543210");
        customer.setId(1L);
        GroceryItem milk = new GroceryItem("Milk", "Dairy", new BigDecimal("2.50"), 10);
        GroceryItem bread = new GroceryItem("Bread", "Bakery", new BigDecimal("1.75"), 5);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(groceryItemRepository.findById(10L)).thenReturn(Optional.of(milk));
        when(groceryItemRepository.findById(11L)).thenReturn(Optional.of(bread));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderRequest req = new OrderRequest();
        req.setCustomerId(1L);
        req.setGroceryItemIds(List.of(10L, 11L));

        OrderResponse res = orderService.create(req);

        assertEquals(new BigDecimal("4.25"), res.getTotalPrice());
        assertEquals(2, res.getGroceryItems().size());
        assertNotNull(res.getOrderDate());
    }

    @Test
    void create_unknownCustomer_throwsNotFound() {
        when(customerRepository.findById(5L)).thenReturn(Optional.empty());

        OrderRequest req = new OrderRequest();
        req.setCustomerId(5L);
        req.setGroceryItemIds(List.of(1L));

        assertThrows(ResourceNotFoundException.class, () -> orderService.create(req));
    }

    @Test
    void create_unknownItem_throwsNotFound() {
        Customer customer = new Customer("Asha", "asha@example.com", "addr", "9876543210");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(groceryItemRepository.findById(77L)).thenReturn(Optional.empty());

        OrderRequest req = new OrderRequest();
        req.setCustomerId(1L);
        req.setGroceryItemIds(List.of(77L));

        assertThrows(ResourceNotFoundException.class, () -> orderService.create(req));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getById_notFound_throws() {
        when(orderRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getById(404L));
    }
}
