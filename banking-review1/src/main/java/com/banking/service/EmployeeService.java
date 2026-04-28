package com.banking.service;

import com.banking.exception.*;
import com.banking.model.Employee;
import com.banking.repository.EmployeeRepository;
import com.banking.thread.AuditLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AuditLogger auditLogger;

    @Transactional
    public Employee addEmployee(Employee employee) {
        if (employeeRepository.existsByEmail(employee.getEmail()))
            throw new DuplicateResourceException("Employee with email already exists: " + employee.getEmail());
        Employee saved = employeeRepository.save(employee);
        auditLogger.log("EMPLOYEE_ADDED", "Employee added: " + saved.getName());
        return saved;
    }

    public List<Employee> getAll() { return employeeRepository.findAll(); }

    public Employee getById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    @Transactional
    public void delete(Long id) {
        Employee e = getById(id);
        employeeRepository.delete(e);
        auditLogger.log("EMPLOYEE_DELETED", "Employee deleted: " + e.getName());
    }
}
