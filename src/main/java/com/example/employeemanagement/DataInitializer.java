package com.example.employeemanagement;

import com.example.employeemanagement.model.Department;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@ConditionalOnProperty(name = "spring.profiles.active", havingValue = "default", matchIfMissing = true)
public class DataInitializer {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @EventListener
    public void onApplicationReady(org.springframework.boot.context.event.ApplicationReadyEvent event) {
        // Only initialize if no data exists
        if (departmentRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        // Create departments
        Department hr = new Department();
        hr.setName("HR");
        hr.setCreationDate(LocalDateTime.now());
        hr = departmentRepository.save(hr);

        Department engineering = new Department();
        engineering.setName("Engineering");
        engineering.setCreationDate(LocalDateTime.now());
        engineering = departmentRepository.save(engineering);

        Department finance = new Department();
        finance.setName("Finance");
        finance.setCreationDate(LocalDateTime.now());
        finance = departmentRepository.save(finance);

        // Create employees
        for (int i = 1; i <= 25; i++) {
            Employee employee = new Employee();
            employee.setName("Employee " + i);
            employee.setDateOfBirth(LocalDate.now().minusYears(25 + i % 10));
            employee.setSalary(50000.0 + i * 1000);
            employee.setAddress("Address " + i);
            employee.setRole("Role " + i);
            employee.setJoiningDate(LocalDate.now().minusYears(i % 5));
            employee.setYearlyBonusPercentage(5.0 + i % 10);

            // Assign to departments
            if (i <= 8) {
                employee.setDepartment(hr);
            } else if (i <= 16) {
                employee.setDepartment(engineering);
            } else {
                employee.setDepartment(finance);
            }

            employee = employeeRepository.save(employee);

            // Set reporting manager (each employee reports to the previous one, except the first)
            if (i > 1) {
                Employee previousEmployee = employeeRepository.findById((long) (i - 1)).orElse(null);
                if (previousEmployee != null) {
                    employee.setReportingManager(previousEmployee);
                    employeeRepository.save(employee);
                }
            }
        }

        // Set department heads
        Employee hrHead = employeeRepository.findByName("Employee 1").stream().findFirst().orElse(null);
        if (hrHead != null) {
            hr.setHead(hrHead);
            departmentRepository.save(hr);
        }

        Employee engHead = employeeRepository.findByName("Employee 9").stream().findFirst().orElse(null);
        if (engHead != null) {
            engineering.setHead(engHead);
            departmentRepository.save(engineering);
        }

        Employee finHead = employeeRepository.findByName("Employee 17").stream().findFirst().orElse(null);
        if (finHead != null) {
            finance.setHead(finHead);
            departmentRepository.save(finance);
        }
    }
}
