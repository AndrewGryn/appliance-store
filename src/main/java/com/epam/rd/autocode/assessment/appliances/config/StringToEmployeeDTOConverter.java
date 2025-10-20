package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToEmployeeDTOConverter implements Converter<String, EmployeeDTO> {

    private final EmployeeService employeeService;

    public StringToEmployeeDTOConverter(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    public EmployeeDTO convert(String source) {
        try {
            Long id = Long.parseLong(source);
            return employeeService.findById(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}