package com.example.lostandfoundapp.repositories;

import com.example.lostandfoundapp.entities.Item;
import com.example.lostandfoundapp.entities.Category;
import com.example.lostandfoundapp.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Integer> {

    List<Item> findByCategory(Category category);

    List<Item> findByUser(User user);

    List<Item> findByStatus(String status);

    List<Item> findByResolved(boolean resolved);

    List<Item> findByStatusAndResolved(String status, boolean resolved);

    @Query("SELECT i FROM Item i WHERE i.category = :category AND i.status = :status")
    List<Item> findByCategoryAndStatus(@Param("category") Category category,
                                       @Param("status") String status);

    @Query("SELECT i FROM Item i WHERE i.location LIKE %:location%")
    List<Item> findByLocationContaining(@Param("location") String location);

    @Query("SELECT i FROM Item i WHERE i.dateReported >= :startDate AND i.dateReported <= :endDate")
    List<Item> findByDateReportedBetween(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);
}