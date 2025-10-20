package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.security.JwtAuthenticationFilter;
import com.epam.rd.autocode.assessment.appliances.security.JwtTokenProvider;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@WebMvcTest(
        controllers = ApplianceController.class,
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Converter.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Config.*"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Security.*")
        }
)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(username = "admin", roles = "ADMIN")
class ApplianceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplianceService applianceService;

    @MockBean
    private ManufacturerService manufacturerService;

    @MockBean
    private ClientService clientService;


    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void shouldRedirectAfterDelete() throws Exception {
        doNothing().when(applianceService).delete(1L);

        mockMvc.perform(get("/appliances/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appliances"));
    }

    @Test
    void shouldShowAddForm() throws Exception {
        when(manufacturerService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/appliances/add"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance"))
                .andExpect(model().attributeExists("manufacturers"));
    }

    @Test
    void shouldAddApplianceSuccessfully() throws Exception {
        when(applianceService.save(any())).thenReturn(new ApplianceDTO());

        mockMvc.perform(post("/appliances/add")
                        .with(csrf())
                        .param("name", "Test Appliance")
                        .param("model", "X100")
                        .param("category", Category.BIG.name())
                        .param("manufacturer.id", "1")
                        .param("powerType", PowerType.AC110.name())
                        .param("characteristic", "Test characteristic")
                        .param("power", "1500")
                        .param("price", "100.00"))
                .andExpect(status().is3xxRedirection()) //
                .andExpect(redirectedUrl("/appliances"));
    }

    @Test
    void shouldEditApplianceSuccessfully() throws Exception {
        ApplianceDTO dto = new ApplianceDTO();
        dto.setId(1L);
        dto.setName("Updated Appliance");

        when(applianceService.findById(1L)).thenReturn(dto);
        when(manufacturerService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/appliances/edit/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeExists("appliance"))
                .andExpect(model().attributeExists("manufacturers"));
    }


}