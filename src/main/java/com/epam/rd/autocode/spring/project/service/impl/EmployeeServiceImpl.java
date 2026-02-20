package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {
    @Autowired
    private final EmployeeRepository employeeRepository;
    @Autowired
    private final ModelMapper modelMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
    }

    private EmployeeDTO convertEmployeeEntityToDto(Employee employee) {
        EmployeeDTO employeeDTO = modelMapper.map(employee, EmployeeDTO.class);
        employeeDTO.setEmail(employee.getEmail());
        employeeDTO.setPassword(employee.getPassword());
        employeeDTO.setName(employee.getName());
        employeeDTO.setPhone(employee.getPhone());
        employeeDTO.setBirthDate(employee.getBirthDate());
        return employeeDTO;
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
//        List<Employee> employees = employeeRepository.findAll();
//        List<EmployeeDTO> employeeDTOS = new ArrayList<>();
//        for (Employee employee : employees) {
//            employeeDTOS.add(convertEmployeeEntityToDto(employee));
//        }
//        return employeeDTOS;
        return employeeRepository.findAll().stream()
                .map(this::convertEmployeeEntityToDto).toList();
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        return convertEmployeeEntityToDto(employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Email "+ email + " not found")));
    }

    @Override
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee) {
        Employee existingEmployee = employeeRepository.findByEmail(email).orElseThrow();
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setPassword(employee.getPassword());
        existingEmployee.setName(employee.getName());
        existingEmployee.setPhone(employee.getPhone());
        existingEmployee.setBirthDate(employee.getBirthDate());
        return convertEmployeeEntityToDto(employeeRepository.save(existingEmployee));
    }

    @Override
    public void deleteEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email).orElseThrow();
        employeeRepository.delete(employee);
    }

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO employee) {
        log.trace("Attempting to add employee with email: {}", employee.getEmail());

        if (employeeRepository.findByEmail(employee.getEmail()).isPresent()) {
            log.error("Failed to add: email {} already exists", employee.getEmail());
            throw new AlreadyExistException("Employee with email "  + employee.getEmail() + " already exists");
        }

        Employee employeeEntity = modelMapper.map(employee, Employee.class);
//        employeeEntity.setEmail(employee.getEmail());
//        employeeEntity.setPassword(employee.getPassword());
//        employeeEntity.setName(employee.getName());
//        employeeEntity.setPhone(employee.getPhone());
//        employeeEntity.setBirthDate(employee.getBirthDate());

        Employee savedEmployee = employeeRepository.save(employeeEntity);

        log.info("Employee with email {} was successfully saved with ID: {}",
                savedEmployee.getEmail(), savedEmployee.getId());

        employee = convertEmployeeEntityToDto(savedEmployee);
        return employee;
    }
}
