package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class HomeController {
    private final ClientRepository clientRepository;

    public HomeController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @GetMapping
    public String home(Model model) {
        model.addAttribute("pageTitle", "Welcome to my book store");
        return "index";
    }
}
