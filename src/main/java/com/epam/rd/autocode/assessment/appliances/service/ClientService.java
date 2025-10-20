package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import java.util.List;

public interface ClientService {
    List<ClientDTO> findAll();

    ClientDTO findById(Long id);

    ClientDTO save(ClientDTO dto);

    ClientDTO update(ClientDTO dto);

    void deleteById(Long id);
}