package com.example.crud.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.crud.entity.Employee;
import com.example.crud.repository.EmployeeRepository;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    public Optional<Employee> getEmployeeByMobile(String mobile) {
        if (mobile == null || mobile.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mobile number is required");
        }
        if (!isValidMobile(mobile)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mobile must be 10 digits and start with 9, 8, or 7 (e.g., 9876543210)");
        }
        return employeeRepository.findByMobile(mobile);
    }

    public Employee saveEmployee(Employee employee) {
        if (employee.getMobile() == null || employee.getMobile().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mobile number is required");
        }
        if (!isValidMobile(employee.getMobile())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mobile must be 10 digits and start with 9, 8, or 7");
        }
        if (employeeRepository.existsByMobile(employee.getMobile())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mobile already paired with another employee");
        }
        return employeeRepository.save(employee);
    }

    public Optional<Employee> updateEmployee(Long id, Employee employee) {
        if (employee.getMobile() == null || employee.getMobile().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mobile number is required");
        }
        if (!isValidMobile(employee.getMobile())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mobile must be 10 digits and start with 9, 8, or 7");
        }
        return employeeRepository.findById(id)
                .map(existing -> {
                    if (employeeRepository.existsByMobileAndIdNot(employee.getMobile(), id)) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Mobile already paired with another employee");
                    }
                    existing.setName(employee.getName());
                    existing.setLastName(employee.getLastName());
                    existing.setAge(employee.getAge());
                    existing.setSalary(employee.getSalary());
                    existing.setCountry(employee.getCountry());
                    existing.setMobile(employee.getMobile());
                    return employeeRepository.save(existing);
                });
    }

    private boolean isValidMobile(String mobile) {
        return mobile.matches("^[987]\\d{9}$");
    }

    public boolean deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            return false;
        }
        employeeRepository.deleteById(id);
        return true;
    }

}