package com.sentinellog.controller;

import com.sentinellog.model.Role;
import com.sentinellog.model.User;
import com.sentinellog.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String landing() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password,
                               Model model) {
        String trimmedUsername = username == null ? "" : username.trim();
        if (trimmedUsername.length() < 3 || password == null || password.length() < 6) {
            model.addAttribute("error", "Username must be at least 3 characters and password at least 6 characters.");
            return "register";
        }
        if (userRepository.existsByUsername(trimmedUsername)) {
            model.addAttribute("error", "Username '" + trimmedUsername + "' is already taken.");
            return "register";
        }

        User user = new User(trimmedUsername, passwordEncoder.encode(password), Role.ANALYST);
        userRepository.save(user);
        return "redirect:/login?registered";
    }
}
