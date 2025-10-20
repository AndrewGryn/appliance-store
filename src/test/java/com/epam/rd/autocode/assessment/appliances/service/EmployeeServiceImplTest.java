package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private ModelMapper modelMapper;
    @InjectMocks private EmployeeServiceImpl employeeService;

    @Test
    void findAll_ShouldReturnList() {
        Employee e = new Employee();
        e.setId(1L);
        e.setName("Alice");
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(1L);
        dto.setName("Alice");

        when(employeeRepository.findAll()).thenReturn(List.of(e));
        when(modelMapper.map(e, EmployeeDTO.class)).thenReturn(dto);

        List<EmployeeDTO> result = employeeService.findAll();
        assertEquals(1, result.size());
    }

    @Test
    void findById_ShouldThrow_WhenMissing() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> employeeService.findById(1L));
    }

    @Test
    void save_ShouldMapAndSave() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setName("Bob");
        Employee entity = new Employee();
        entity.setName("Bob");

        when(modelMapper.map(dto, Employee.class)).thenReturn(entity);
        when(employeeRepository.save(entity)).thenReturn(entity);
        when(modelMapper.map(entity, EmployeeDTO.class)).thenReturn(dto);

        EmployeeDTO result = employeeService.save(dto);
        assertEquals("Bob", result.getName());
    }

    @Test
    void deleteById_ShouldCallRepo() {
        employeeService.deleteById(2L);
        verify(employeeRepository, times(1)).deleteById(2L);
    }
    @Test
    void update_ShouldSaveUpdatedEmployee() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(1L);
        dto.setName("Updated");

        Employee e = new Employee();
        e.setId(1L);
        e.setName("Updated");

        when(modelMapper.map(dto, Employee.class)).thenReturn(e);
        when(employeeRepository.save(e)).thenReturn(e);
        when(modelMapper.map(e, EmployeeDTO.class)).thenReturn(dto);

        EmployeeDTO result = employeeService.update(dto);

        assertEquals("Updated", result.getName());
        verify(employeeRepository, times(1)).save(e);
    }

    @Test
    void findById_ShouldReturnEmployee_WhenExists() {
        Employee e = new Employee();
        e.setId(2L);
        e.setName("Anna");
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(2L);
        dto.setName("Anna");

        when(employeeRepository.findById(2L)).thenReturn(Optional.of(e));
        when(modelMapper.map(e, EmployeeDTO.class)).thenReturn(dto);

        EmployeeDTO result = employeeService.findById(2L);
        assertEquals("Anna", result.getName());
    }
}