package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceImplTest {
    @Mock
    private EmployeeRepository employeeRepository;
    @Spy
    private ModelMapper modelMapper = new ModelMapper();
    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void testGetAllEmployees(){
        // arrange
        List<Employee> employees = List.of(
                new Employee(1L, "employee_one@gg.com", "1234","Elena", "592013056", LocalDate.of(1977, 12, 5)),
                new Employee(1L, "employee_two@gg.com", "0987","Pavel", "567890123", LocalDate.of(1980, 3, 23))
        );
        // mocked
        when(employeeRepository.findAll()).thenReturn(employees);

        // act
        List<EmployeeDTO> employeeDTOS = employeeService.getAllEmployees();

        // assert
        assertNotNull(employeeDTOS);
        assertEquals(2, employeeDTOS.size());
        verify(employeeRepository, times(1)).findAll();
    }

    @Test
    void testGetEmployeeByEmail(){
        // arrange
        Employee employee = new Employee(1L, "employee_one@gg.com",
                "1234","Elena", "592013056",
                LocalDate.of(1977, 12, 5));
        when(employeeRepository.findByEmail("employee_one@gg.com")).thenReturn(Optional.of(employee));

        // act
        EmployeeDTO employeeDTO = employeeService.getEmployeeByEmail("employee_one@gg.com");

        // assert
        assertNotNull(employee);
        assertEquals("employee_one@gg.com", employeeDTO.getEmail());
        assertEquals("1234", employeeDTO.getPassword());
        assertEquals("Elena", employeeDTO.getName());
        assertEquals("592013056", employeeDTO.getPhone());
        assertEquals(LocalDate.of(1977, 12, 5), employeeDTO.getBirthDate());

        verify(employeeRepository, times(1)).findByEmail("employee_one@gg.com");
    }

    @Test
    void testGetEmployeeByEmail_EmailNotFound() {
        // arrange
        when(employeeRepository.findByEmail("employee_one@gg.com")).thenReturn(Optional.empty());

        // act & assert
        assertThrows(NotFoundException.class,
                () -> employeeService.getEmployeeByEmail("employee_one@gg.com"));
        verify(employeeRepository, times(1)).findByEmail("employee_one@gg.com");
    }

    @Test
    void testUpdateEmployeeByEmail() {
        // arrange
        Employee existingEmployee = new Employee(1L, "employee_one@gg.com",
                "1234","Elena", "592013056",
                LocalDate.of(1977, 12, 5));
        EmployeeDTO updatedEmployeeDtoData = new EmployeeDTO("employee_one@gg.com",
                "0000","Elena", "7654329999",
                LocalDate.of(1977, 12, 5));

        when(employeeRepository.findByEmail("employee_one@gg.com")).thenReturn(Optional.of(existingEmployee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(
                invocationOnMock -> invocationOnMock.getArgument(0)
        );

        // act
        EmployeeDTO updatedEmployeeDTO = employeeService.updateEmployeeByEmail("employee_one@gg.com", updatedEmployeeDtoData);

        // assert
        assertNotNull(updatedEmployeeDTO);
        assertEquals("employee_one@gg.com", updatedEmployeeDTO.getEmail());
        assertEquals("0000", updatedEmployeeDTO.getPassword());
        assertEquals("Elena", updatedEmployeeDTO.getName());
        assertEquals("7654329999", updatedEmployeeDTO.getPhone());
        assertEquals(LocalDate.of(1977, 12, 5), updatedEmployeeDTO.getBirthDate());

        verify(employeeRepository).save(existingEmployee);
    }

    @Test
    void testDeleteEmployeeByEmail(){
        // arrange
        Employee existingEmployee = new Employee(1L, "employee_one@gg.com",
                "1234","Elena", "592013056",
                LocalDate.of(1977, 12, 5));

        when(employeeRepository.findByEmail("employee_one@gg.com")).thenReturn(Optional.of(existingEmployee));

        // act
        employeeService.deleteEmployeeByEmail("employee_one@gg.com");

        // assert
        verify(employeeRepository).delete(existingEmployee);
        verify(employeeRepository).findByEmail("employee_one@gg.com");
    }

    @Test
    void testAddEmployee(){
        // arrange
        EmployeeDTO newEmployeeDTO = new EmployeeDTO("employee_one@gg.com",
                "0000","Elena", "7654329999",
                LocalDate.of(1977, 12, 5));
        Employee newEmployee = new Employee(1L, "employee_one@gg.com",
                "0000","Elena", "7654329999",
                LocalDate.of(1977, 12, 5));

        when(employeeRepository.save(any(Employee.class))).thenReturn(newEmployee);

        // act
        EmployeeDTO addedEmployee = employeeService.addEmployee(newEmployeeDTO);

        // assert
        assertNotNull(addedEmployee);
        assertNotNull(newEmployee.getId());
        assertEquals(newEmployeeDTO.getEmail(), addedEmployee.getEmail());
        assertEquals(newEmployeeDTO.getPassword(), addedEmployee.getPassword());
        assertEquals(newEmployeeDTO.getName(), addedEmployee.getName());
        assertEquals(newEmployeeDTO.getPhone(), addedEmployee.getPhone());
        assertEquals(newEmployeeDTO.getBirthDate(), addedEmployee.getBirthDate());

        verify(employeeRepository, times(1)).save(any(Employee.class));
    }












}
