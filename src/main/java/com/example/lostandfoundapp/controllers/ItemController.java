package com.example.lostandfoundapp.controllers;

import com.example.lostandfoundapp.entities.Category;
import com.example.lostandfoundapp.entities.Item;
import com.example.lostandfoundapp.entities.User;
import com.example.lostandfoundapp.services.CategoryService;
import com.example.lostandfoundapp.services.ItemService;
import com.example.lostandfoundapp.services.DiscussionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Controller
@RequestMapping("/items")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private DiscussionService discussionService;

    @GetMapping("/browse")
    public String browseItems(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Item> items = itemService.findAllItems();
        List<Category> categories = categoryService.findAllCategories();

        model.addAttribute("items", items);
        model.addAttribute("categories", categories);
        return "items-browse";
    }

    @GetMapping("/add")
    public String addItemPage(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Category> categories = categoryService.findAllCategories();
        model.addAttribute("categories", categories);
        return "item-add";
    }

    @PostMapping("/add")
    public String addItem(@RequestParam("itemName") String itemName,
                          @RequestParam("description") String description,
                          @RequestParam("status") String status,
                          @RequestParam("dateReported") String dateReported,
                          @RequestParam("location") String location,
                          @RequestParam("contactInfo") String contactInfo,
                          @RequestParam("categoryId") Integer categoryId,
                          @RequestParam(value = "image", required = false) MultipartFile image,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Category category = categoryService.findById(categoryId);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "Invalid category");
            return "redirect:/items/add";
        }

        Item newItem = new Item();
        newItem.setItemName(itemName);
        newItem.setDescription(description);
        newItem.setStatus(status);
        newItem.setDateReported(LocalDate.parse(dateReported));
        newItem.setLocation(location);
        newItem.setContactInfo(contactInfo);
        newItem.setCategory(category);
        newItem.setUser(user);

        if (image != null && !image.isEmpty()) {
            try {
                String uploadDir = "src/main/resources/static/images/";
                java.io.File directory = new java.io.File(uploadDir);
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                String originalFilename = image.getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                String newFilename = System.currentTimeMillis() + "_" + itemName.replaceAll(" ", "_") + fileExtension;

                String filePath = uploadDir + newFilename;
                java.nio.file.Path path = java.nio.file.Paths.get(filePath);
                java.nio.file.Files.copy(image.getInputStream(), path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

                newItem.setImagePath(newFilename);

            } catch (Exception e) {
                e.printStackTrace();
                redirectAttributes.addFlashAttribute("error", "Failed to upload image: " + e.getMessage());
                return "redirect:/items/add";
            }
        }

        itemService.saveItem(newItem);

        redirectAttributes.addFlashAttribute("message", "Item added successfully!");
        return "redirect:/items/browse";
    }

    @GetMapping("/view")
    public String viewItem(@RequestParam("id") Integer itemId,
                           ModelMap model,
                           HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Item item = itemService.findById(itemId);
        if (item == null) {
            model.addAttribute("error", "Item not found");
            return "redirect:/items/browse";
        }

        model.addAttribute("item", item);
        model.addAttribute("discussions", discussionService.findByItemId(itemId));
        return "item-view";
    }

    @GetMapping("/edit")
    public String editItemPage(@RequestParam("id") Integer itemId,
                               ModelMap model,
                               HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Item item = itemService.findById(itemId);
        if (item == null) {
            return "redirect:/items/browse";
        }

        if (!item.getUser().getId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
            return "redirect:/items/browse";
        }

        List<Category> categories = categoryService.findAllCategories();
        model.addAttribute("item", item);
        model.addAttribute("categories", categories);
        return "item-edit";
    }

    @PostMapping("/edit")
    public String editItem(@RequestParam("itemId") Integer itemId,
                           @RequestParam("itemName") String itemName,
                           @RequestParam("description") String description,
                           @RequestParam("status") String status,
                           @RequestParam("dateReported") String dateReported,
                           @RequestParam("location") String location,
                           @RequestParam("contactInfo") String contactInfo,
                           @RequestParam("categoryId") Integer categoryId,
                           @RequestParam(value = "resolved", required = false) boolean resolved,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Item item = itemService.findById(itemId);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Item not found");
            return "redirect:/items/browse";
        }

        if (!item.getUser().getId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
            redirectAttributes.addFlashAttribute("error", "You don't have permission to edit this item");
            return "redirect:/items/browse";
        }

        Category category = categoryService.findById(categoryId);

        item.setItemName(itemName);
        item.setDescription(description);
        item.setStatus(status);
        item.setDateReported(LocalDate.parse(dateReported));
        item.setLocation(location);
        item.setContactInfo(contactInfo);
        item.setCategory(category);
        item.setResolved(resolved);

        itemService.saveItem(item);

        redirectAttributes.addFlashAttribute("message", "Item updated successfully!");
        return "redirect:/items/view?id=" + itemId;
    }

    @PostMapping("/delete")
    public String deleteItem(@RequestParam("itemId") Integer itemId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Item item = itemService.findById(itemId);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Item not found");
            return "redirect:/items/browse";
        }

        if (!item.getUser().getId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
            redirectAttributes.addFlashAttribute("error", "You don't have permission to delete this item");
            return "redirect:/items/browse";
        }

        itemService.deleteItem(itemId);

        redirectAttributes.addFlashAttribute("message", "Item deleted successfully!");
        return "redirect:/items/browse";
    }

    @PostMapping("/search")
    public String searchItems(@RequestParam(value = "categoryId", required = false) Integer categoryId,
                              @RequestParam(value = "status", required = false) String status,
                              @RequestParam(value = "location", required = false) String location,
                              @RequestParam(value = "startDate", required = false) String startDate,
                              @RequestParam(value = "endDate", required = false) String endDate,
                              ModelMap model,
                              HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Item> items;

        if (categoryId != null && status != null) {
            Category category = categoryService.findById(categoryId);
            items = itemService.findByCategoryAndStatus(category, status);
        } else if (categoryId != null) {
            Category category = categoryService.findById(categoryId);
            items = itemService.findByCategory(category);
        } else if (status != null) {
            items = itemService.findByStatus(status);
        } else if (location != null && !location.trim().isEmpty()) {
            items = itemService.searchByLocation(location);
        } else if (startDate != null && endDate != null) {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            items = itemService.findByDateRange(start, end);
        } else {
            items = itemService.findAllItems();
        }

        List<Category> categories = categoryService.findAllCategories();

        model.addAttribute("items", items);
        model.addAttribute("categories", categories);
        return "items-browse";
    }

    @GetMapping("/my-items")
    public String myItems(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Item> items = itemService.findByUser(user);
        model.addAttribute("items", items);
        return "my-items";
    }
}