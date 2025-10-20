package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.security.JwtAuthenticationFilter;
import com.epam.rd.autocode.assessment.appliances.security.JwtTokenProvider;
import com.epam.rd.autocode.assessment.appliances.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = OrdersController.class,
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Converter.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Config.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Security.*")
        }
)
@AutoConfigureMockMvc(addFilters = false)
class OrdersControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private OrderService orderService;
    @MockBean private ClientService clientService;
    @MockBean private EmployeeService employeeService;
    @MockBean private ApplianceService applianceService;

    @MockBean private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockBean private JwtTokenProvider jwtTokenProvider;

    @Test
    @WithMockUser
    void shouldListOrders() throws Exception {

        ClientDTO client = new ClientDTO(1L, "John", "john@mail.com", "1234", "1111-2222-3333-4444");
        EmployeeDTO employee = new EmployeeDTO(1L, "Anna", "anna@mail.com", "abcd", "Sales");
        OrderDTO order = new OrderDTO(1L, 1001L, true, client, employee);

        Page<OrderDTO> page = new PageImpl<>(List.of(order));


        when(orderService.findAllPaged(nullable(String.class), any(Pageable.class)))
                .thenReturn(page);


        mockMvc.perform(get("/orders")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortField", "id")
                        .param("sortDir", "asc")
                        .contentType(MediaType.TEXT_HTML))
                .andExpect(status().isOk())
                .andExpect(view().name("order/orders"))
                .andExpect(model().attributeExists("orders"))
                .andExpect(model().attributeExists("currentPage"))
                .andExpect(model().attributeExists("totalPages"))
                .andExpect(model().attributeExists("totalItems"));
    }

    @Test
    @WithMockUser
    void shouldShowAddForm() throws Exception {
        mockMvc.perform(get("/orders/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/newOrder"))
                .andExpect(model().attributeExists("order"));
    }

    @Test
    void shouldCreateOrderAndRedirect() throws Exception {
        ClientDTO client = new ClientDTO(1L, "John", "john@mail.com", "1234", "1111-2222-3333-4444");
        EmployeeDTO employee = new EmployeeDTO(1L, "Anna", "anna@mail.com", "abcd", "Sales");
        OrderDTO dto = new OrderDTO(null, 1010L, false, client, employee);

        when(orderService.save(any())).thenReturn(new OrderDTO(10L, 1010L, false, client, employee));

        mockMvc.perform(post("/orders/add")
                        .flashAttr("order", dto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
    }

    @Test
    @WithMockUser
    void shouldOpenEditForm() throws Exception {
        ClientDTO client = new ClientDTO(1L, "John", "john@mail.com", "1234", "1111-2222-3333-4444");
        EmployeeDTO employee = new EmployeeDTO(1L, "Anna", "anna@mail.com", "abcd", "Sales");
        when(orderService.findById(5L))
                .thenReturn(new OrderDTO(5L, 2002L, true, client, employee));

        mockMvc.perform(get("/orders/edit/5"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/editOrder"))
                .andExpect(model().attributeExists("order"));
    }

    @Test
    void shouldDeleteOrderAndRedirect() throws Exception {
        doNothing().when(orderService).delete(7L);

        mockMvc.perform(get("/orders/delete/7"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
    }
}
