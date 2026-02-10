package com.example.jobportal.controller;

import com.example.jobportal.model.User;
import com.example.jobportal.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserService userService; // Using Service

    @GetMapping("/signup")
    public String showSignupPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String fullName,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String role,
                               RedirectAttributes redirectAttributes) {

        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setRole(role);

        boolean isRegistered = userService.registerUser(newUser);

        if (isRegistered) {
            // Success notification
            redirectAttributes.addFlashAttribute("successMsg", "Account created successfully! Please login.");
            return "redirect:/login";
        } else {
            // Error: Email already exists
            // Instead of returning "register", we REDIRECT to /signup
            redirectAttributes.addFlashAttribute("emailError", "Email is already registered!");
            return "redirect:/signup";
        }
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/signin")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        User user = userService.login(email, password);

        if (user != null) {
            session.setAttribute("loggedInUser", user);
            if ("jobseeker".equals(user.getRole())) {
                return "redirect:/seeker/dashboard";
            } else {
                return "redirect:/recruiter/dashboard";
            }
        }

        redirectAttributes.addFlashAttribute("loginError", "Invalid Email or Password");
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}