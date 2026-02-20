package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }
    @GetMapping
    public String findAllEmployees(Model model){
        model.addAttribute("allemployees", service.getAllEmployees());
        return "employees";
    }

    @GetMapping("/add")
    public String addEmployeeForm() {
        return "add-employee-form";
    }

    @PostMapping("/add")
    public String addEmployee(Model model,
                              @ModelAttribute("addEmployee") EmployeeDTO employeeDTO) {
        try{
            model.addAttribute("addEmployee", service.addEmployee(employeeDTO));
            return "redirect:/employees";
        } catch (AlreadyExistException e) {
            model.addAttribute("errorMessage", "Employee with email " + employeeDTO.getEmail() + " is already exist");
            model.addAttribute("addEmployee", employeeDTO);
            return "add-employee-form";
        }
    }

    @GetMapping("/update/{email}")
    public String updateEmployeeForm(Model model,
                                     @PathVariable(value = "email") String email) {
        model.addAttribute("updateEmployee", service.getEmployeeByEmail(email));
        return "update-employee-form";
    }

    @PostMapping("/update/{email}")
    public String updateEmployee(@PathVariable(value = "email") String email,
            @ModelAttribute("updateEmployee") EmployeeDTO employeeDTO) {
        service.updateEmployeeByEmail(email, employeeDTO);
        return "redirect:/employees";
    }

    @GetMapping("/delete/{email}")
    public String deleteEmployee(Model model,
                                 @PathVariable(value = "email") String email) {
        service.deleteEmployeeByEmail(email);
        return "redirect:/employees";
    }

    @GetMapping("/find")
    public String findEmployeeByEmail(Model model, @RequestParam(value = "email", required = false) String email) {
        if (email != null && !email.isEmpty()) {
            try {
                model.addAttribute("employee", service.getEmployeeByEmail(email));
            } catch (NotFoundException e) {
                model.addAttribute("errorMessage", "Employee with email " + email + " not found");
            }
        }
        return "find-employee-form";
    }


}
