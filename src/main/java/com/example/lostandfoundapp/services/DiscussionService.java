package com.example.lostandfoundapp.services;

import com.example.lostandfoundapp.entities.Discussion;
import com.example.lostandfoundapp.entities.Item;
import com.example.lostandfoundapp.repositories.DiscussionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiscussionService {

    @Autowired
    private DiscussionRepository discussionRepository;

    public List<Discussion> findByItem(Item item) {
        return discussionRepository.findByItem(item);
    }

    public List<Discussion> findByItemId(Integer itemId) {
        return discussionRepository.findByItem_Id(itemId);
    }

    public void saveDiscussion(Discussion discussion) {
        discussionRepository.save(discussion);
    }

    public void deleteDiscussion(Integer id) {
        discussionRepository.deleteById(id);
    }
}