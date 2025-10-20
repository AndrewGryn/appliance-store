package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToClientDTOConverter implements Converter<String, ClientDTO> {

    private final ClientService clientService;

    public StringToClientDTOConverter(ClientService clientService) {
        this.clientService = clientService;
    }

    @Override
    public ClientDTO convert(String source) {
        try {
            Long id = Long.parseLong(source);
            return clientService.findById(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}