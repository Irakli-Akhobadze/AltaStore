package com.example.altastore.controller;

import com.example.altastore.entity.User;
import com.example.altastore.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("form") RegisterForm form,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            return "register";
        }

        try {
            User user = new User();
            user.setFirstName(form.getFirstName());
            user.setLastName(form.getLastName());
            user.setEmail(form.getEmail());
            user.setPhoneNumber(form.getPhoneNumber());
            userService.register(user, form.getPassword());
            model.addAttribute("success", "რეგისტრაცია წარმატებით დასრულდა. ახლა შედით სისტემაში.");
            return "login";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {
        try {
            User user = userService.login(email, password);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getFirstName());
            return "redirect:/";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    @Getter
    @Setter
    public static class RegisterForm {

        @NotBlank(message = "სახელი აუცილებელია.")
        @Pattern(regexp = "^[ა-ჰA-Za-z]{2,40}$", message = "სახელი უნდა შეიცავდეს მხოლოდ ასოებს.")
        private String firstName;

        @NotBlank(message = "გვარი აუცილებელია.")
        @Pattern(regexp = "^[ა-ჰA-Za-z]{2,50}$", message = "გვარი უნდა შეიცავდეს მხოლოდ ასოებს.")
        private String lastName;

        @NotBlank(message = "ელფოსტა აუცილებელია.")
        @Email(message = "ელფოსტის ფორმატი არასწორია.")
        private String email;

        @NotBlank(message = "ტელეფონი აუცილებელია.")
        @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "ტელეფონის ფორმატი არასწორია.")
        private String phoneNumber;

        @NotBlank(message = "პაროლი აუცილებელია.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,30}$", message = "პაროლი უნდა შეიცავდეს მინიმუმ 8 სიმბოლოს, ასოსა და ციფრს.")
        private String password;
    }
}
