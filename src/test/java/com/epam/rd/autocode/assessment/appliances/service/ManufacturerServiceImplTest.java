package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {

    @Mock private ManufacturerRepository manufacturerRepository;
    @Mock private ApplianceRepository applianceRepository;
    @Mock private ModelMapper modelMapper;

    @InjectMocks private ManufacturerServiceImpl manufacturerService;

    @Test
    void findAll_ShouldReturnList() {
        Manufacturer m = new Manufacturer();
        m.setId(1L);
        m.setName("Samsung");
        ManufacturerDTO dto = new ManufacturerDTO();
        dto.setId(1L);
        dto.setName("Samsung");

        when(manufacturerRepository.findAll()).thenReturn(List.of(m));
        when(modelMapper.map(m, ManufacturerDTO.class)).thenReturn(dto);

        List<ManufacturerDTO> result = manufacturerService.findAll();
        assertEquals(1, result.size());
    }

    @Test
    void findById_ShouldThrow_WhenMissing() {
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> manufacturerService.findById(1L));
    }

    @Test
    void delete_ShouldThrow_WhenExistsLinkedAppliance() {
        when(applianceRepository.existsByManufacturerId(5L)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> manufacturerService.delete(5L));
    }
    @Test
    void delete_ShouldDelete_WhenNoLinkedAppliances() {
        when(applianceRepository.existsByManufacturerId(1L)).thenReturn(false);
        manufacturerService.delete(1L);
        verify(manufacturerRepository, times(1)).deleteById(1L);
    }

    @Test
    void save_ShouldMapAndPersistManufacturer() {
        ManufacturerDTO dto = new ManufacturerDTO();
        dto.setName("LG");

        Manufacturer m = new Manufacturer();
        m.setName("LG");

        when(modelMapper.map(dto, Manufacturer.class)).thenReturn(m);
        when(manufacturerRepository.save(m)).thenReturn(m);
        when(modelMapper.map(m, ManufacturerDTO.class)).thenReturn(dto);

        ManufacturerDTO result = manufacturerService.save(dto);

        assertEquals("LG", result.getName());
        verify(manufacturerRepository).save(m);
    }
}