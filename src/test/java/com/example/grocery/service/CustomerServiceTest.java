package com.example.grocery.service;

import com.example.grocery.entity.Customer;
import com.example.grocery.exception.ConflictException;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.repository.CustomerRepository;
import com.example.grocery.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private OrderRepository orderRepository;
    @InjectMocks
    private CustomerService customerService;

    private Customer sample() {
        return new Customer("Asha", "asha@example.com", "12 MG Road", "9876543210");
    }

    @Test
    void create_savesCustomer() {
        Customer c = sample();
        when(customerRepository.existsByEmail(c.getEmail())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer saved = customerService.create(c);

        assertEquals("Asha", saved.getName());
        verify(customerRepository).save(c);
    }

    @Test
    void create_duplicateEmail_throwsConflict() {
        Customer c = sample();
        when(customerRepository.existsByEmail(c.getEmail())).thenReturn(true);

        assertThrows(ConflictException.class, () -> customerService.create(c));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void getById_notFound_throws() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> customerService.getById(99L));
    }

    @Test
    void delete_withOrders_throwsConflict() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sample()));
        when(orderRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> customerService.delete(1L));
        verify(customerRepository, never()).delete(any());
    }

    @Test
    void delete_withoutOrders_deletes() {
        Customer c = sample();
        when(customerRepository.findById(1L)).thenReturn(Optional.of(c));
        when(orderRepository.existsByCustomerId(1L)).thenReturn(false);

        customerService.delete(1L);

        verify(customerRepository).delete(c);
    }
}
