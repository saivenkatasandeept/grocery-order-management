package com.example.grocery.repository;

import com.example.grocery.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerId(Long customerId);

    boolean existsByCustomerId(Long customerId);

    boolean existsByItemsId(Long groceryItemId);
}
