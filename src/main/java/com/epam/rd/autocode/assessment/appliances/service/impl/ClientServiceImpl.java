package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;


    @Loggable
    @Override
    public List<ClientDTO> findAll() {
        log.info("👥 Отримання всіх клієнтів");
        return clientRepository.findAll()
                .stream()
                .map(c -> modelMapper.map(c, ClientDTO.class))
                .collect(Collectors.toList());
    }


    @Loggable
    @Override
    public ClientDTO findById(Long id) {
        log.info("🔍 Пошук клієнта за ID {}", id);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Клієнта не знайдено: " + id));
        return modelMapper.map(client, ClientDTO.class);
    }


    @Loggable
    @Override
    public ClientDTO save(ClientDTO dto) {
        log.info("💾 Додавання клієнта {}", dto.getName());
        Client client = modelMapper.map(dto, Client.class);
        Client saved = clientRepository.save(client);
        return modelMapper.map(saved, ClientDTO.class);
    }


    @Loggable
    @Override
    public ClientDTO update(ClientDTO dto) {
        log.info("✏️ Оновлення клієнта ID {}", dto.getId());
        Client existing = clientRepository.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Клієнта не знайдено: " + dto.getId()));


        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setCard(dto.getCard());
        existing.setPassword(dto.getPassword());

        Client updated = clientRepository.save(existing);
        return modelMapper.map(updated, ClientDTO.class);
    }


    @Loggable
    @Override
    public void deleteById(Long id) {
        log.warn("🗑 Видалення клієнта ID {}", id);
        if (!clientRepository.existsById(id)) {
            throw new EntityNotFoundException("Клієнта не знайдено: " + id);
        }
        clientRepository.deleteById(id);
    }
}