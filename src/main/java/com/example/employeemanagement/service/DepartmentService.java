package com.example.employeemanagement.service;

import com.example.employeemanagement.model.Department;
import com.example.employeemanagement.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {
    @Autowired
    private DepartmentRepository departmentRepository;

    public Department createDepartment(Department department) {
        if (departmentRepository.findByName(department.getName()).isPresent()) {
            throw new RuntimeException("Department with name " + department.getName() + " already exists");
        }
        department.setCreationDate(LocalDateTime.now());
        return departmentRepository.save(department);
    }

    public Department updateDepartment(Long id, Department departmentDetails) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        department.setName(departmentDetails.getName());
        department.setHead(departmentDetails.getHead());
        return departmentRepository.save(department);
    }

    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        if (!department.getEmployees().isEmpty()) {
            throw new RuntimeException("Cannot delete department with assigned employees");
        }
        departmentRepository.deleteById(id);
    }

    public Page<Department> getAllDepartments(Pageable pageable, boolean expandEmployees) {
        Page<Department> departments = departmentRepository.findAll(pageable);
        if (expandEmployees) {
            departments.forEach(d -> d.getEmployees().size()); // Lazy load employees
        }
        return departments;
    }

    public Optional<Department> getDepartmentById(Long id, boolean expandEmployees) {
        if (expandEmployees) {
            return departmentRepository.findByIdWithEmployees(id);
        }
        return departmentRepository.findById(id);
    }

    public Optional<Department> findByName(String name) {
        return departmentRepository.findByName(name);
    }
}