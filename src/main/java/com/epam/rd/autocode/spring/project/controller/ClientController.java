package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/clients")
public class ClientController {
    private final ClientService service;
    private final ModelAndView modelAndView = new ModelAndView();

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping
    public String findAllClients(Model model) {
        model.addAttribute("allclients", service.getAllClients());
        return "clients";
    }

    @GetMapping("/add")
    public String addClientForm() {
        return "add-client-form";
    }

    @PostMapping("/add")
    public String addClient(Model model,
                            @ModelAttribute(value = "addClient") ClientDTO clientDTO) {
        try {
            model.addAttribute("addClient", service.addClient(clientDTO));
            return "redirect:/clients";
        } catch (AlreadyExistException e) {
            model.addAttribute("errorMessage", "Client with email " + clientDTO.getEmail() + " is already exist");
            model.addAttribute("addClient", clientDTO);
            return "add-client-form";
        }
    }

    @GetMapping("/update/{email}")
    public String updateClientForm(Model model, @PathVariable(value = "email") String email) {
        model.addAttribute("updateClient", service.getClientByEmail(email));
        return "update-client-form";
    }

    @PostMapping("/update/{email}")
    public String updateClient(
            @PathVariable(value = "email") String email,
            @ModelAttribute("updateClient") ClientDTO clientDTO) {
        service.updateClientByEmail(email, clientDTO);
        return "redirect:/clients";
    }

    @GetMapping("/delete/{email}")
    public String deleteClient(Model model,
            @PathVariable(value = "email") String email) {
        service.deleteClientByEmail(email);
        return "redirect:/clients";
    }

    @GetMapping("/find")
    public String findClientByEmail(@RequestParam(name = "email", required = false) String email,
                                    Model model) {
        if (email != null && !email.isEmpty()) {
            try {
                model.addAttribute("client",
                        service.getClientByEmail(email));
            } catch (NotFoundException e) {
                model.addAttribute("errorMessage",
                        "Client with email " + email + " not found");
            }
        }
        return "find-client-form";
    }
}
