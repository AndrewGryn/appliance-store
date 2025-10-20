package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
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
class ClientServiceImplTest {

    @Mock private ClientRepository clientRepository;
    @Mock private ModelMapper modelMapper;
    @InjectMocks private ClientServiceImpl clientService;

    @Test
    void findAll_ShouldReturnMappedDTOs() {
        Client c = new Client();
        c.setId(1L);
        c.setName("John");
        ClientDTO dto = new ClientDTO();
        dto.setId(1L);
        dto.setName("John");

        when(clientRepository.findAll()).thenReturn(List.of(c));
        when(modelMapper.map(c, ClientDTO.class)).thenReturn(dto);

        List<ClientDTO> result = clientService.findAll();
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getName());
    }

    @Test
    void findById_ShouldReturnClient() {
        Client c = new Client();
        c.setId(1L);
        c.setName("John");
        ClientDTO dto = new ClientDTO();
        dto.setId(1L);
        dto.setName("John");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(c));
        when(modelMapper.map(c, ClientDTO.class)).thenReturn(dto);

        ClientDTO result = clientService.findById(1L);
        assertEquals("John", result.getName());
    }

    @Test
    void findById_ShouldThrow_WhenMissing() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> clientService.findById(1L));
    }

    @Test
    void save_ShouldPersistClient() {
        ClientDTO dto = new ClientDTO();
        dto.setName("New");
        Client entity = new Client();
        entity.setName("New");

        when(modelMapper.map(dto, Client.class)).thenReturn(entity);
        when(clientRepository.save(entity)).thenReturn(entity);
        when(modelMapper.map(entity, ClientDTO.class)).thenReturn(dto);

        ClientDTO result = clientService.save(dto);
        assertEquals("New", result.getName());
        verify(clientRepository, times(1)).save(entity);
    }

    @Test
    void deleteById_ShouldThrow_WhenNotExists() {
        when(clientRepository.existsById(9L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> clientService.deleteById(9L));
    }
    @Test
    void update_ShouldThrow_WhenClientNotFound() {
        ClientDTO dto = new ClientDTO();
        dto.setId(99L);
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> clientService.update(dto));
        verify(clientRepository, times(1)).findById(99L);
    }

    @Test
    void deleteById_ShouldDelete_WhenClientExists() {
        when(clientRepository.existsById(1L)).thenReturn(true);
        clientService.deleteById(1L);
        verify(clientRepository, times(1)).deleteById(1L);
    }
}