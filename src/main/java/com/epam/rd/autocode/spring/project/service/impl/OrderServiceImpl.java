package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    private final OrderRepository orderRepository;
    @Autowired
    private final ClientRepository clientRepository;
    @Autowired
    private final EmployeeRepository employeeRepository;
    @Autowired
    private final ModelMapper modelMapper;

    public OrderServiceImpl(OrderRepository orderRepository, ClientRepository clientRepository,
                            EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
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

    private List<BookItem> convertListOfBookItemsDtoToListItems(List<BookItemDTO> bookItemDTOS) {
        return bookItemDTOS.stream().map(bookItemDTO ->
                modelMapper.map(bookItemDTO, BookItem.class)).toList();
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
    @Transactional
    public OrderDTO addOrder(OrderDTO order) {
        log.info("Attempting to add order with list of books: {}", order.getBookItems());
        Order newOrder = modelMapper.map(order, Order.class);

        Client client = clientRepository.findByEmail(order.getClientEmail())
                .orElseThrow(() -> new NotFoundException("Client not found with email: " + order.getClientEmail()));
        Employee employee = employeeRepository.findByEmail(order.getEmployeeEmail())
                .orElseThrow(() -> new NotFoundException("Employee not found with email: " + order.getEmployeeEmail()));

        newOrder.setClient(client);
        newOrder.setEmployee(employee);
        newOrder.setOrderDate(order.getOrderDate());
        newOrder.setPrice(order.getPrice());
        newOrder.setBookItems(convertListOfBookItemsDtoToListItems(order.getBookItems()));

        Order savedOrder = orderRepository.save(newOrder);
        return modelMapper.map(savedOrder, OrderDTO.class);
    }

    @Override
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream().map(this::convertOrderToOrderDto).toList();
    }
}
