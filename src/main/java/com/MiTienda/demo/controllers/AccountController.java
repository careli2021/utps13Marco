package com.MiTienda.demo.controllers;

import com.MiTienda.demo.models.*;
import com.MiTienda.demo.repositories.AppUserRepository;
import jakarta.validation.Valid;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.*;
import org.springframework.web.bind.annotation.*;

@Controller
public class AccountController {
    @Autowired
    private AppUserRepository repo;

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute(new RegisterDto());
        model.addAttribute("success", false);
        return "register";
    }

    @PostMapping("/register")
    public String register(Model model,
            @Valid @ModelAttribute RegisterDto registerDto,
            BindingResult result) {
        if (!registerDto.getPassword().equals(
                registerDto.getConfirmPassword())) {
            result.addError(new FieldError("registerDto",
                "confirmPassword",
                "Password y Confirm Password no coinciden"));
        }
        AppUser appUser = repo.findByEmail(registerDto.getEmail());
        if (appUser != null) {
            result.addError(new FieldError("registerDto",
                "email", "El email ya esta registrado"));
        }
        if (result.hasErrors()) { return "register"; }
        try {
            var bCrypt = new BCryptPasswordEncoder();
            AppUser newUser = new AppUser();
            newUser.setFirstName(registerDto.getFirstName());
            newUser.setLastName(registerDto.getLastName());
            newUser.setEmail(registerDto.getEmail());
            newUser.setPhone(registerDto.getPhone());
            newUser.setAddress(registerDto.getAddress());
            newUser.setRole("client");
            newUser.setCreatedAt(new Date());
            newUser.setPassword(
                bCrypt.encode(registerDto.getPassword()));
            repo.save(newUser);
            model.addAttribute("registerDto", new RegisterDto());
            model.addAttribute("success", true);
        } catch (Exception ex) {
            result.addError(new FieldError("registerDto",
                "firstName", ex.getMessage()));
        }
        return "register";
    }
}
