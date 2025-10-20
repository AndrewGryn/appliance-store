package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @Loggable
    @GetMapping
    public String listEmployees(Model model) {
        log.info("📋 Відображення списку працівників");
        model.addAttribute("employees", employeeService.findAll());
        return "employee/employees";
    }

    @Loggable
    @GetMapping("/add")
    public String newEmployeeForm(Model model) {
        log.info("🆕 Відкриття форми додавання працівника");
        model.addAttribute("employee", new EmployeeDTO());
        return "employee/newEmployee";
    }

    @Loggable
    @PostMapping("/add-employee")
    public String saveEmployee(@Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
                               BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "employee/newEmployee";
        }
        employeeService.save(employeeDTO);
        return "redirect:/employees";
    }

    @Loggable
    @GetMapping("/{id}/edit")
    public String editEmployeeForm(@PathVariable Long id, Model model) {
        model.addAttribute("employee", employeeService.findById(id));
        return "employee/newEmployee";
    }

    @Loggable
    @PostMapping("/{id}/edit")
    public String updateEmployee(@PathVariable Long id,
                                 @Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
                                 BindingResult result) {
        if (result.hasErrors()) {
            return "employee/newEmployee";
        }
        employeeDTO.setId(id);
        employeeService.update(employeeDTO);
        return "redirect:/employees";
    }

    @Loggable
    @GetMapping("/{id}/delete")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteById(id);
        return "redirect:/employees";
    }
}