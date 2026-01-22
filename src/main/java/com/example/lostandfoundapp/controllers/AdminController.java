package com.example.lostandfoundapp.controllers;

import com.example.lostandfoundapp.entities.Category;
import com.example.lostandfoundapp.entities.Item;
import com.example.lostandfoundapp.entities.User;
import com.example.lostandfoundapp.services.CategoryService;
import com.example.lostandfoundapp.services.ItemService;
import com.example.lostandfoundapp.services.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/dashboard")
    public String dashboard(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        long totalItems = itemService.countAllItems();
        List<User> allUsers = userService.findAllUsers();
        List<Item> recentItems = itemService.findAllItems();
        List<Category> categories = categoryService.findAllCategories();

        model.addAttribute("totalItems", totalItems);
        model.addAttribute("totalUsers", allUsers.size());
        model.addAttribute("recentItems", recentItems);
        model.addAttribute("categories", categories);

        return "admin-dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        return "admin-users";
    }

    @PostMapping("/users/deactivate")
    public String deactivateUser(@RequestParam("userId") Integer userId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        User user = userService.findById(userId);
        if (user != null) {
            user.setActive(false);
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("message", "User deactivated successfully");
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/users/activate")
    public String activateUser(@RequestParam("userId") Integer userId,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {

        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        User user = userService.findById(userId);
        if (user != null) {
            user.setActive(true);
            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("message", "User activated successfully");
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/items")
    public String manageItems(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        List<Item> items = itemService.findAllItems();
        model.addAttribute("items", items);
        return "admin-items";
    }

    @PostMapping("/items/delete")
    public String deleteInappropriateItem(@RequestParam("itemId") Integer itemId,
                                          HttpSession session,
                                          RedirectAttributes redirectAttributes) {

        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        itemService.deleteItem(itemId);
        redirectAttributes.addFlashAttribute("message", "Item deleted successfully");

        return "redirect:/admin/items";
    }

    @GetMapping("/categories")
    public String manageCategories(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        List<Category> categories = categoryService.findAllCategories();
        model.addAttribute("categories", categories);
        return "admin-categories";
    }

    @PostMapping("/categories/add")
    public String addCategory(@RequestParam("categoryName") String categoryName,
                              @RequestParam("description") String description,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        Category category = new Category();
        category.setCategoryName(categoryName);
        category.setDescription(description);

        categoryService.saveCategory(category);
        redirectAttributes.addFlashAttribute("message", "Category added successfully");

        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete")
    public String deleteCategory(@RequestParam("categoryId") Integer categoryId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        User admin = (User) session.getAttribute("user");
        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        categoryService.deleteCategory(categoryId);
        redirectAttributes.addFlashAttribute("message", "Category deleted successfully");

        return "redirect:/admin/categories";
    }

    @GetMapping("/reports")
    public String viewReports(ModelMap model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        long totalItems = itemService.countAllItems();
        List<Item> lostItems = itemService.findByStatus("LOST");
        List<Item> foundItems = itemService.findByStatus("FOUND");
        List<User> allUsers = userService.findAllUsers();

        model.addAttribute("totalItems", totalItems);
        model.addAttribute("lostItemsCount", lostItems.size());
        model.addAttribute("foundItemsCount", foundItems.size());
        model.addAttribute("totalUsers", allUsers.size());

        return "admin-reports";
    }
}