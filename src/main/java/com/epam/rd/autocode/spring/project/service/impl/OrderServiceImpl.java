package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private final OrderRepository orderRepository;

    @Autowired
    private final ModelMapper modelMapper;
    public OrderServiceImpl(OrderRepository orderRepository, ModelMapper modelMapper) {
        this.orderRepository = orderRepository;
        this.modelMapper = modelMapper;
    }

    private OrderDTO convertOrderToOrderDto(Order order) {
        OrderDTO orderDTO = modelMapper.map(order, OrderDTO.class);
        orderDTO.setClientEmail(order.getClient().getEmail());
        orderDTO.setEmployeeEmail(order.getEmployee().getEmail());
        orderDTO.setOrderDate(order.getOrderDate());
        orderDTO.setPrice(order.getPrice());
        orderDTO.setBookItems(convertListOfBookItemToListOfBookItemDto(order.getBookItems()));
        return orderDTO;
    }

    private List<BookItemDTO> convertListOfBookItemToListOfBookItemDto(List<BookItem> bookItems) {
        return  bookItems.stream().map(bookItem ->
                modelMapper.map(bookItem, BookItemDTO.class)).toList();
    }

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        List<Order> orders = orderRepository.findByClientEmail(clientEmail);
        if (orders.isEmpty()) throw new NotFoundException("Email " + clientEmail + " not found");
        return orders.stream().map(this::convertOrderToOrderDto).toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        List<Order> orders = orderRepository.findByEmployeeEmail(employeeEmail);
        if (orders.isEmpty()) throw new NotFoundException("Email " + employeeEmail + " not found");
        return orders.stream().map(this::convertOrderToOrderDto).toList();
    }

    @Override
    public OrderDTO addOrder(OrderDTO order) {
        Order newOrder = modelMapper.map(order, Order.class);
        newOrder.getClient().setEmail(order.getClientEmail());
        newOrder.getEmployee().setEmail(order.getEmployeeEmail());
        newOrder.setOrderDate(order.getOrderDate());
        newOrder.setPrice(order.getPrice());

        order = convertOrderToOrderDto(orderRepository.save(newOrder));
        return order;
    }
}
