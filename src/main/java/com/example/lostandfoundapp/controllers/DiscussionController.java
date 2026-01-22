package com.example.lostandfoundapp.controllers;

import com.example.lostandfoundapp.entities.Discussion;
import com.example.lostandfoundapp.entities.Item;
import com.example.lostandfoundapp.entities.User;
import com.example.lostandfoundapp.services.DiscussionService;
import com.example.lostandfoundapp.services.ItemService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;
import java.util.List;

@Controller
@RequestMapping("/discussion")
public class DiscussionController {

    @Autowired
    private DiscussionService discussionService;

    @Autowired
    private ItemService itemService;

    @PostMapping("/add")
    public String addDiscussion(@RequestParam("itemId") Integer itemId,
                                @RequestParam("message") String message,
                                HttpSession session,
                                ModelMap model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Item item = itemService.findById(itemId);
        if (item == null) {
            return "redirect:/items/browse";
        }

        Discussion discussion = new Discussion();
        discussion.setItem(item);
        discussion.setUser(user);
        discussion.setMessage(message);
        discussion.setPostedAt(Instant.now());

        discussionService.saveDiscussion(discussion);

        return "redirect:/items/view?id=" + itemId;
    }

    @GetMapping("/view")
    public String viewDiscussions(@RequestParam("itemId") Integer itemId,
                                  ModelMap model,
                                  HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Item item = itemService.findById(itemId);
        List<Discussion> discussions = discussionService.findByItemId(itemId);

        model.addAttribute("item", item);
        model.addAttribute("discussions", discussions);
        return "discussions-view";
    }
}