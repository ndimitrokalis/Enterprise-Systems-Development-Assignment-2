package com.example.lostandfoundapp.repositories;

import com.example.lostandfoundapp.entities.Discussion;
import com.example.lostandfoundapp.entities.Item;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscussionRepository extends JpaRepository<Discussion, Integer> {

    List<Discussion> findByItem(Item item);

    List<Discussion> findByItem_Id(Integer itemId);
}