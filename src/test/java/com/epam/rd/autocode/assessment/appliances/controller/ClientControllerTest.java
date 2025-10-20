package com.epam.rd.autocode.assessment.appliances.controller;


import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.security.JwtAuthenticationFilter;
import com.epam.rd.autocode.assessment.appliances.security.JwtTokenProvider;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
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
        controllers = ClientController.class,
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Converter.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Config.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Security.*")
        }
)
@AutoConfigureMockMvc(addFilters = false)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClientService clientService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    @WithMockUser
    void shouldListClients() throws Exception {
        when(clientService.findAll()).thenReturn(List.of(
                new ClientDTO(1L, "John", "john@mail.com", "1234", "1111-2222-3333-4444"),
                new ClientDTO(2L, "Mary", "mary@mail.com", "abcd", "5555-6666-7777-8888")
        ));

        mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/clients"))
                .andExpect(model().attributeExists("clients"));
    }

    @Test
    @WithMockUser
    void shouldShowAddForm() throws Exception {
        mockMvc.perform(get("/clients/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    void shouldCreateClientAndRedirect() throws Exception {
        ClientDTO dto = new ClientDTO(null, "Mike", "mike@mail.com", "pass", "1234-5678-9012-3456");
        when(clientService.save(any())).thenReturn(new ClientDTO(10L, dto.getName(), dto.getEmail(), dto.getPassword(), dto.getCard()));

        mockMvc.perform(post("/clients/add")
                        .flashAttr("client", dto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));
    }

    @Test
    @WithMockUser
    void shouldOpenEditForm() throws Exception {
        when(clientService.findById(3L)).thenReturn(
                new ClientDTO(3L, "Kate", "kate@mail.com", "xxxx", "9999-8888-7777-6666")
        );

        mockMvc.perform(get("/clients/3/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeExists("client"));
    }

    @Test
    void shouldUpdateClientAndRedirect() throws Exception {
        ClientDTO dto = new ClientDTO(3L, "Kate 2", "kate2@mail.com", "yyyy", "9999-8888-7777-6666");
        when(clientService.update(any())).thenReturn(dto);

        mockMvc.perform(post("/clients/3/edit")
                        .flashAttr("client", dto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));
    }

    @Test
    void shouldDeleteClientAndRedirect() throws Exception {
        doNothing().when(clientService).deleteById(4L);

        mockMvc.perform(get("/clients/4/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));
    }
}