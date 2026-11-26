package com.example.grocery.service;

import com.example.grocery.entity.GroceryItem;
import com.example.grocery.exception.ConflictException;
import com.example.grocery.exception.ResourceNotFoundException;
import com.example.grocery.repository.GroceryItemRepository;
import com.example.grocery.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GroceryItemService {

    private final GroceryItemRepository groceryItemRepository;
    private final OrderRepository orderRepository;

    public GroceryItemService(GroceryItemRepository groceryItemRepository, OrderRepository orderRepository) {
        this.groceryItemRepository = groceryItemRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public GroceryItem create(GroceryItem item) {
        item.setId(null);
        return groceryItemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<GroceryItem> getAll() {
        return groceryItemRepository.findAll();
    }

    @Transactional(readOnly = true)
    public GroceryItem getById(Long id) {
        return groceryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grocery item", id));
    }

    @Transactional
    public GroceryItem update(Long id, GroceryItem updated) {
        GroceryItem existing = getById(id);
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setPrice(updated.getPrice());
        existing.setQuantity(updated.getQuantity());
        return groceryItemRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        GroceryItem existing = getById(id);
        if (orderRepository.existsByItemsId(id)) {
            throw new ConflictException("Cannot delete grocery item " + id + " because it is part of existing orders");
        }
        groceryItemRepository.delete(existing);
    }
}
