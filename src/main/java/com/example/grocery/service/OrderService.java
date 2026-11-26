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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final GroceryItemRepository groceryItemRepository;

    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        GroceryItemRepository groceryItemRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.groceryItemRepository = groceryItemRepository;
    }

    @Transactional
    public OrderResponse create(OrderRequest request) {
        Order order = new Order();
        apply(order, request);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAll() {
        return orderRepository.findAll().stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return OrderResponse.from(findOrder(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        return orderRepository.findByCustomerId(customerId).stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse update(Long id, OrderRequest request) {
        Order order = findOrder(id);
        apply(order, request);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public void delete(Long id) {
        orderRepository.delete(findOrder(id));
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    /** Resolves the customer and items, then sets date and total price (sum of item prices). */
    private void apply(Order order, OrderRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        Set<Long> uniqueIds = new LinkedHashSet<>(request.getGroceryItemIds());
        List<GroceryItem> items = new ArrayList<>();
        for (Long itemId : uniqueIds) {
            items.add(groceryItemRepository.findById(itemId)
                    .orElseThrow(() -> new ResourceNotFoundException("Grocery item", itemId)));
        }

        BigDecimal total = items.stream()
                .map(GroceryItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setCustomer(customer);
        order.setItems(items);
        order.setOrderDate(request.getOrderDate() != null ? request.getOrderDate() : LocalDate.now());
        order.setTotalPrice(total);
    }
}
