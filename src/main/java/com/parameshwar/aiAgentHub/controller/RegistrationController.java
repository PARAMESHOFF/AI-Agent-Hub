
package com.parameshwar.aiAgentHub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.parameshwar.aiAgentHub.entity.AppUser;
import com.parameshwar.aiAgentHub.service.UserService;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/signup")
    public String showSignupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String registerUser(
            @ModelAttribute AppUser user,
            Model model) {

        String result = userService.registerUser(user);

        if (result.equals("Email already registered")) {
            model.addAttribute("error", result);
            return "signup";
        }

        return "redirect:/?registered";
    }
}
