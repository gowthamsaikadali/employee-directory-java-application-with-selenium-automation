package com.teamb.employee.controller;

import com.teamb.employee.model.Employee;
import com.teamb.employee.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
public class EmployeeController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("employees", employeeRepository.findAll());
        return "index";
    }

    // READ - Get all employees
    @GetMapping("/employees")
    @ResponseBody
    public List<Employee> getEmployees() {
        return employeeRepository.findAll();
    }

    // CREATE - Add employee
    @PostMapping("/employees")
    @ResponseBody
    public Employee addEmployee(@RequestBody Employee employee) {
        return employeeRepository.save(employee);
    }

    // UPDATE - Update employee by ID
    @PutMapping("/employees/{id}")
    @ResponseBody
    public Employee updateEmployee(@PathVariable Long id,
                                   @RequestBody Employee updated) {
        Optional<Employee> existing = employeeRepository.findById(id);
        if (existing.isPresent()) {
            Employee emp = existing.get();
            emp.setName(updated.getName());
            return employeeRepository.save(emp);
        }
        throw new RuntimeException("Employee not found with id: " + id);
    }

    // DELETE - Delete employee by ID
    @DeleteMapping("/employees/{id}")
    @ResponseBody
    public String deleteEmployee(@PathVariable Long id) {
        employeeRepository.deleteById(id);
        return "Employee deleted successfully";
    }
}