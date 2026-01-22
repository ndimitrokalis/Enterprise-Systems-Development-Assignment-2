package com.example.lostandfoundapp.services;

import com.example.lostandfoundapp.entities.Item;
import com.example.lostandfoundapp.entities.Category;
import com.example.lostandfoundapp.entities.User;
import com.example.lostandfoundapp.repositories.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;

    public List<Item> findAllItems() {
        return itemRepository.findAll();
    }

    public Item findById(Integer id) {
        return itemRepository.findById(id).orElse(null);
    }

    public List<Item> findByCategory(Category category) {
        return itemRepository.findByCategory(category);
    }

    public List<Item> findByUser(User user) {
        return itemRepository.findByUser(user);
    }

    public List<Item> findByStatus(String status) {
        return itemRepository.findByStatus(status);
    }

    public List<Item> findByStatusAndResolved(String status, boolean resolved) {
        return itemRepository.findByStatusAndResolved(status, resolved);
    }

    public List<Item> findByCategoryAndStatus(Category category, String status) {
        return itemRepository.findByCategoryAndStatus(category, status);
    }

    public List<Item> searchByLocation(String location) {
        return itemRepository.findByLocationContaining(location);
    }

    public List<Item> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return itemRepository.findByDateReportedBetween(startDate, endDate);
    }

    public void saveItem(Item item) {
        itemRepository.save(item);
    }

    public void deleteItem(Integer id) {
        itemRepository.deleteById(id);
    }

    public long countAllItems() {
        return itemRepository.count();
    }
}