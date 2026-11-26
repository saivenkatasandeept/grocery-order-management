package com.example.grocery.service;

import com.example.grocery.entity.Customer;
import com.example.grocery.exception.ConflictException;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.repository.CustomerRepository;
import com.example.grocery.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Customer create(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new ConflictException("Customer already exists with email: " + customer.getEmail());
        }
        customer.setId(null);
        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    @Transactional
    public Customer update(Long id, Customer updated) {
        Customer existing = getById(id);
        if (customerRepository.existsByEmailAndIdNot(updated.getEmail(), id)) {
            throw new ConflictException("Another customer already uses email: " + updated.getEmail());
        }
        existing.setName(updated.getName());
        existing.setEmail(updated.getEmail());
        existing.setAddress(updated.getAddress());
        existing.setPhone(updated.getPhone());
        return customerRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Customer existing = getById(id);
        if (orderRepository.existsByCustomerId(id)) {
            throw new ConflictException("Cannot delete customer " + id + " because they have existing orders");
        }
        customerRepository.delete(existing);
    }
}
