package com.example.creatingservicesfortheweb.employee.controller;

import com.example.creatingservicesfortheweb.employee.model.Employee;
import com.example.creatingservicesfortheweb.employee.repository.EmployeeRepository;

import java.util.Optional;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/")
public class EmployeeController {

    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping({"", "/employees"})
    public String getEmployees(Model model) {
        model.addAttribute("employees", employeeRepository.findAll());
        return "employees";
    }

    @PostMapping("/employees/add")
    public String addEmployees(@RequestParam String name,
                              @RequestParam Integer salary,
                              RedirectAttributes redirectAttributes) {
        if (name.isEmpty()) {
            return redirectWithMessage("Name is required.", true, redirectAttributes);
        }
        if (salary == null || salary <= 0) {
            return redirectWithMessage("Salary must be zero or greater.", true, redirectAttributes);
        }
        Employee newEmployee = new Employee();
        newEmployee.setName(name.trim());
        newEmployee.setSalary(salary);
        Employee saved = employeeRepository.save(newEmployee);
        return redirectWithMessage(
                "Employee %s (ID %d) added.".formatted(saved.getName(), saved.getId()),
                false,
                redirectAttributes
        );
    }

    @PostMapping("/employees/update")
    public String updateEmployees(@RequestParam Long id,
                                 @RequestParam String name,
                                 @RequestParam Integer salary,
                                 RedirectAttributes redirectAttributes) {
        if (id == null || id <= 0) {
            return redirectWithMessage("A valid employee ID is required for updates.", true, redirectAttributes);
        }
        if (name.isEmpty()) {
            return redirectWithMessage("Name is required.", true, redirectAttributes);
        }
        if (salary == null || salary < 0) {
            return redirectWithMessage("Salary must be zero or greater.", true, redirectAttributes);
        }

        Optional<Employee> existing = employeeRepository.findById(id);
        if (existing.isEmpty()) {
            return redirectWithMessage("Employee with ID %d not found.".formatted(id), true, redirectAttributes);
        }

        Employee employee = existing.get();
        employee.setName(name.trim());
        employee.setSalary(salary);
        employeeRepository.save(employee);
        return redirectWithMessage("Employee %d updated.".formatted(id), false, redirectAttributes);
    }

    private String redirectWithMessage(String message, boolean error, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("message", message);
        redirectAttributes.addFlashAttribute("messageType", error ? "error" : "success");
        return "redirect:/employees";
    }
}
