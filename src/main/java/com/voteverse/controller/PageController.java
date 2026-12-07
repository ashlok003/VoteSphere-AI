package com.voteverse.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
public class PageController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Home");
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("title", "About");
        return "about";
    }

    @GetMapping("/candidates")
    public String candidates(Model model) {
        model.addAttribute("title", "Candidates");
        return "candidates";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model,
                            @SessionAttribute(name = "token", required = false) String token,
                            @SessionAttribute(name = "userName", required = false) String userName,
                            @SessionAttribute(name = "userEmail", required = false) String userEmail,
                            @SessionAttribute(name = "role", required = false) String role,
                            @SessionAttribute(name = "votingStatus", required = false) String votingStatus) {

        model.addAttribute("title", "Dashboard");
        model.addAttribute("token", token);
        model.addAttribute("userName", userName);
        model.addAttribute("userEmail", userEmail);
        model.addAttribute("role", role);
        model.addAttribute("votingStatus", votingStatus);

        if ("ROLE_ADMIN".equals(role)) {
            return "admin-dashboard";
        }
        return "voter-dashboard";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:/";
    }
}
