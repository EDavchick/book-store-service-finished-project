package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public String getAllOrders(Model model) {
        List<OrderDTO> orders = service.getAllOrders();
        if (orders.isEmpty()) {
            model.addAttribute("message", "No order has yet");
        }
        model.addAttribute("allOrders", orders);
        return "orders";
    }
    // addOrder
    @GetMapping("/add")
    public String addOrderForm(Model model) {
        model.addAttribute("addOrder", new OrderDTO()); // Создаем пустой объект для формы
        return "add-order-form";
    }

    @PostMapping("/add")
    public String addOrder(@ModelAttribute("addOrder") OrderDTO orderDTO) {
        service.addOrder(orderDTO);
        return "redirect:/orders"; // Редирект на список всех заказов
    }

    // findOrdersByClient
    @GetMapping("/findByClient")
    public String findOrdersByClient(@RequestParam(name = "email", required = false) String email,
                                     Model model) {
        if (email != null && !email.isEmpty()) {
            try {
                List<OrderDTO> clientOrders = service.getOrdersByClient(email);
                model.addAttribute("clientOrders", clientOrders);
            } catch (NotFoundException e) {
                model.addAttribute("errorMessage", "No orders found for this email: " + email);
            }
        }
        return "find-by-client-order-form";
    }

    // findOrdersByEmployee
    @GetMapping("/findByEmployee")
    public String findOrdersByEmployee(@RequestParam(name = "email", required = false) String email,
                                     Model model) {
        if (email != null && !email.isEmpty()) {
            try {
                List<OrderDTO> employeeOrders = service.getOrdersByEmployee(email);
                model.addAttribute("employeeOrders", employeeOrders);
            } catch (NotFoundException e) {
                model.addAttribute("errorMessage", "No orders found for this email: " + email);
            }
        }
        return "find-by-employee-order-form";
    }
}
