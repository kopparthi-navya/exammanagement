package com.nec.controller;

import com.nec.entity.User;
import com.nec.service.UserService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    // ✅ Show registration form (GET request for UI)
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register"; // templates/register.html
    }

    // ✅ Handle form submission (from browser form)
    @PostMapping("/register-form")
    public String registerViaForm(@ModelAttribute("user") User user, Model model) {
        userService.saveUser(user);
        model.addAttribute("message", "User registered successfully!");
        return "redirect:/"; // redirect to index.html after registration
    }

    // ✅ JSON-based registration (Postman or REST client)
    @PostMapping("/register")
    @ResponseBody
    public ResponseEntity<String> registerUserJson(@RequestBody User user) {
        userService.saveUser(user);
        return ResponseEntity.ok("User registered successfully via JSON");
    }

    // ✅ Get all users (for Postman or frontend)
    @GetMapping("/all")
    @ResponseBody
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // ✅ Get user by ID
    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(404).body("User not found with ID: " + id);
        }
    }
}
