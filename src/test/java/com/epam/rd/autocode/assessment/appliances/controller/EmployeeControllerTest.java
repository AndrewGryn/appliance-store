package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.security.JwtAuthenticationFilter;
import com.epam.rd.autocode.assessment.appliances.security.JwtTokenProvider;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = EmployeeController.class,
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Converter.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Config.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Security.*")
        }
)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private EmployeeService employeeService;

    @MockBean private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockBean private JwtTokenProvider jwtTokenProvider;

    @Test
    @WithMockUser
    void shouldListEmployees() throws Exception {
        when(employeeService.findAll()).thenReturn(List.of(
                new EmployeeDTO(1L, "Ann", "ann@mail.com", "123456", "Sales"),
                new EmployeeDTO(2L, "Bob", "bob@mail.com", "654321", "Support")
        ));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/employees"))
                .andExpect(model().attributeExists("employees"));
    }

    @Test
    @WithMockUser
    void shouldShowAddForm() throws Exception {
        mockMvc.perform(get("/employees/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    void shouldCreateEmployeeAndRedirect() throws Exception {
        EmployeeDTO dto = new EmployeeDTO(null, "Max", "max@mail.com", "qwerty", "IT");
        when(employeeService.save(any())).thenReturn(new EmployeeDTO(10L, "Max", "max@mail.com", "qwerty", "IT"));

        mockMvc.perform(post("/employees/add-employee")
                        .flashAttr("employee", dto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));
    }

    @Test
    @WithMockUser
    void shouldOpenEditForm() throws Exception {
        when(employeeService.findById(6L)).thenReturn(new EmployeeDTO(6L, "Neo", "neo@mail.com", "matrix", "R&D"));

        mockMvc.perform(get("/employees/6/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("employee/newEmployee"))
                .andExpect(model().attributeExists("employee"));
    }

    @Test
    void shouldUpdateEmployeeAndRedirect() throws Exception {
        EmployeeDTO dto = new EmployeeDTO(6L, "Neo Updated", "neo2@mail.com", "matrix2", "R&D");
        when(employeeService.update(any())).thenReturn(dto);

        mockMvc.perform(post("/employees/6/edit")
                        .flashAttr("employee", dto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));
    }

    @Test
    void shouldDeleteEmployeeAndRedirect() throws Exception {
        doNothing().when(employeeService).deleteById(8L);

        mockMvc.perform(get("/employees/8/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/employees"));
    }
}