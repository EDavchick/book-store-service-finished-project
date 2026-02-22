package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @InjectMocks
    private OrderServiceImpl orderService;
    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @Test
    void testGetOrdersByClient() {
        // arrange
        Client client1 = new Client(1L, "maya@gg.com", "1234", "Maya", BigDecimal.valueOf(2000));
        Client client2 = new Client(2L, "helen@gg.com", "1234", "Helen", BigDecimal.valueOf(3000));
        Employee employee1 = new Employee(1L, "employee_one@gg.com", "1234","Kevin", "592013056", LocalDate.of(1977, 12, 5));
        Employee employee2 = new Employee(2L, "employee_two@gg.com", "1234","Louse", "592013056", LocalDate.of(1977, 12, 5));

        Order order1 = new Order(1L, client1, employee1,
                LocalDateTime.of(2026, 1, 31, 16, 25),
                BigDecimal.valueOf(25),
                List.of(new BookItem(), new BookItem()));
        Order order2 = new Order(2L, client2, employee2,
                LocalDateTime.of(2026, 2, 12, 16, 25),
                BigDecimal.valueOf(35),
                List.of(new BookItem(), new BookItem()));
        Order order3 = new Order(3L, client1, employee2,
                LocalDateTime.of(2026, 1, 31, 16, 25),
                BigDecimal.valueOf(20),
                List.of(new BookItem(), new BookItem()));

        List<Order> orders = List.of(order1, order2, order3);

        // mocked
        when(orderRepository.findByClientEmail("maya@gg.com")).thenReturn(List.of(order1, order3));

        // act
        List<OrderDTO> orderDTOS = orderService.getOrdersByClient("maya@gg.com");

        // assert
        assertNotNull(orderDTOS);
        assertEquals(2, orderDTOS.size(), "Should return 2 orders for Maya");
        assertEquals("maya@gg.com", orderDTOS.get(0).getClientEmail());
        assertEquals("maya@gg.com", orderDTOS.get(1).getClientEmail());
        assertEquals(BigDecimal.valueOf(25), orderDTOS.get(0).getPrice());
        assertEquals(BigDecimal.valueOf(20), orderDTOS.get(1).getPrice());
        verify(orderRepository, times(1))
                .findByClientEmail("maya@gg.com");
    }

    @Test
    void testGetOrdersByClient_EmailNotFound(){
        when(orderRepository.findByClientEmail("maya@gg.com"))
                .thenReturn(List.of());

        assertThrows(NotFoundException.class, ()->
                orderService.getOrdersByClient("maya@gg.com"));
        verify(orderRepository, times(1))
                .findByClientEmail("maya@gg.com");
    }

    @Test
    void testGetOrdersByEmployee() {
        // arrange
        Client client1 = new Client(1L, "maya@gg.com", "1234", "Maya", BigDecimal.valueOf(2000));
        Client client2 = new Client(2L, "helen@gg.com", "1234", "Helen", BigDecimal.valueOf(3000));
        Employee employee = new Employee(1L, "employee_one@gg.com", "1234","Kevin", "592013056", LocalDate.of(1977, 12, 5));

        Order order1 = new Order(1L, client1, employee,
                LocalDateTime.of(2026, 1, 31, 16, 25),
                BigDecimal.valueOf(25),
                List.of(new BookItem(), new BookItem()));
        Order order2 = new Order(2L, client2, employee,
                LocalDateTime.of(2026, 2, 12, 16, 25),
                BigDecimal.valueOf(35),
                List.of(new BookItem(), new BookItem()));
        Order order3 = new Order(3L, client1, employee,
                LocalDateTime.of(2026, 1, 30, 16, 25),
                BigDecimal.valueOf(20),
                List.of(new BookItem(), new BookItem()));

        List<Order> orders = List.of(order1, order2, order3);

        // mocked
        when(orderRepository.findByEmployeeEmail("employee_one@gg.com")).thenReturn(orders);

        // act
        List<OrderDTO> orderDTOS = orderService.getOrdersByEmployee("employee_one@gg.com");

        // assert
        assertNotNull(orderDTOS);
        assertEquals(3, orderDTOS.size(), "Should return 3 orders for Kevin");
        assertEquals("employee_one@gg.com", orderDTOS.get(0).getEmployeeEmail());
        assertEquals("employee_one@gg.com", orderDTOS.get(1).getEmployeeEmail());
        assertEquals("employee_one@gg.com", orderDTOS.get(2).getEmployeeEmail());
        assertEquals(LocalDateTime.of(2026, 1, 31, 16, 25),
                orderDTOS.get(0).getOrderDate());
    }

    @Test
    void testAddOrder() {
        // arrange
        Client client = new Client(1L, "helen@gg.com", "1234", "Helen", BigDecimal.valueOf(3000));
        Employee employee = new Employee(1L, "employee_one@gg.com", "1234","Kevin", "592013056", LocalDate.of(1977, 12, 5));
        Order newOrder = new Order(1L, client, employee,
                LocalDateTime.of(2026, 1, 31, 16, 25),
                BigDecimal.valueOf(25),
                List.of(new BookItem(), new BookItem()));

        ClientDTO clientDTO = new ClientDTO("helen@gg.com", "1234", "Helen", BigDecimal.valueOf(3000));
        EmployeeDTO employeeDTO = new EmployeeDTO("employee_one@gg.com", "1234","Kevin", "592013056", LocalDate.of(1977, 12, 5));
        OrderDTO newOrderDTO = new OrderDTO(clientDTO.getEmail(), employeeDTO.getEmail(),
                LocalDateTime.of(2026, 1, 31, 16, 25),
                BigDecimal.valueOf(25),
                List.of(new BookItemDTO(), new BookItemDTO()));

        // mocked
        when(clientRepository.findByEmail(newOrderDTO.getClientEmail()))
                .thenReturn(Optional.of(client));
        when(employeeRepository.findByEmail(newOrderDTO.getEmployeeEmail()))
                .thenReturn(Optional.of(employee));
        when(orderRepository.save(any(Order.class))).thenReturn(newOrder);

        // act
        OrderDTO addedOrder = orderService.addOrder(newOrderDTO);

        // assert
        assertNotNull(addedOrder);
        assertEquals(newOrderDTO.getOrderDate(), addedOrder.getOrderDate());
        assertEquals(newOrderDTO.getClientEmail(), addedOrder.getClientEmail());
        assertEquals(newOrderDTO.getEmployeeEmail(), addedOrder.getEmployeeEmail());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testConvertOrderToOrderDto(){
        Client client = new Client(1L, "helen@gg.com", "1234", "Helen", BigDecimal.valueOf(3000));
        Employee employee = new Employee(1L, "employee_one@gg.com", "1234","Kevin", "592013056", LocalDate.of(1977, 12, 5));
        Order order = new Order(1L, client, employee,
                LocalDateTime.of(2026, 1, 31, 16, 25),
                BigDecimal.valueOf(25),
                List.of(new BookItem(), new BookItem()));

        OrderDTO orderDTO = modelMapper.map(order, OrderDTO.class);
        List<BookItemDTO> expectedListDtos = order.getBookItems().stream()
                .map(item -> modelMapper.map(item, BookItemDTO.class))
                .toList();

        // assert
        assertEquals(order.getClient().getEmail(), orderDTO.getClientEmail());
        assertEquals(order.getEmployee().getEmail(), orderDTO.getEmployeeEmail());
        assertEquals(order.getOrderDate(), orderDTO.getOrderDate());
        assertEquals(order.getPrice(), orderDTO.getPrice());
        assertEquals(expectedListDtos, orderDTO.getBookItems());
    }
}
