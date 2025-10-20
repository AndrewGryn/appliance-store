package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock private ApplianceRepository applianceRepository;
    @Mock private ManufacturerRepository manufacturerRepository;
    @Mock private ModelMapper modelMapper;

    @InjectMocks
    private ApplianceServiceImpl applianceService;

    @Test
    void findAll_ShouldReturnMappedDTOs() {
        Appliance appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("TV");

        ApplianceDTO dto = new ApplianceDTO();
        dto.setId(1L);
        dto.setName("TV");

        when(applianceRepository.findAll()).thenReturn(List.of(appliance));
        when(modelMapper.map(appliance, ApplianceDTO.class)).thenReturn(dto);

        List<ApplianceDTO> result = applianceService.findAll();

        assertEquals(1, result.size());
        assertEquals("TV", result.get(0).getName());
        verify(applianceRepository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnMappedDTO_WhenExists() {
        Appliance appliance = new Appliance();
        appliance.setId(1L);
        appliance.setName("TV");

        ApplianceDTO dto = new ApplianceDTO();
        dto.setId(1L);
        dto.setName("TV");

        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance));
        when(modelMapper.map(appliance, ApplianceDTO.class)).thenReturn(dto);

        ApplianceDTO result = applianceService.findById(1L);

        assertEquals("TV", result.getName());
    }

    @Test
    void findById_ShouldThrowException_WhenNotFound() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> applianceService.findById(1L));
    }

    @Test
    void save_ShouldMapAndSaveAppliance() {
        ApplianceDTO dto = new ApplianceDTO();
        dto.setName("TV");

        Appliance appliance = new Appliance();
        appliance.setName("TV");

        when(modelMapper.map(dto, Appliance.class)).thenReturn(appliance);
        when(applianceRepository.save(appliance)).thenReturn(appliance);
        when(modelMapper.map(appliance, ApplianceDTO.class)).thenReturn(dto);

        ApplianceDTO result = applianceService.save(dto);

        assertEquals("TV", result.getName());
        verify(applianceRepository, times(1)).save(appliance);
    }

    @Test
    void delete_ShouldCallRepository() {
        applianceService.delete(5L);
        verify(applianceRepository, times(1)).deleteById(5L);
    }


    @Test
    void searchAppliances_ShouldCallFindAll_WhenKeywordEmpty() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("id").ascending());
        when(applianceRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

        Page<ApplianceDTO> result = applianceService.searchAppliances("", 0, 5, "id", "ASC");

        verify(applianceRepository, times(1)).findAll(any(Pageable.class));
        assertTrue(result.isEmpty());
    }

    @Test
    void searchAppliances_ShouldCallFindByName_WhenKeywordPresent() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("name").descending());
        when(applianceRepository.findByNameContainingIgnoreCase(eq("TV"), any(Pageable.class)))
                .thenReturn(Page.empty());

        applianceService.searchAppliances("TV", 0, 5, "name", "DESC");

        verify(applianceRepository, times(1))
                .findByNameContainingIgnoreCase(eq("TV"), any(Pageable.class));
    }
}