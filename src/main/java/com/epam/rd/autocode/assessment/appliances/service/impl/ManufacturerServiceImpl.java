package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service

public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;
    private final ModelMapper modelMapper;
    private ApplianceRepository applianceRepository;


    public ManufacturerServiceImpl(ManufacturerRepository manufacturerRepository, ModelMapper modelMapper) {
        this.manufacturerRepository = manufacturerRepository;
        this.modelMapper = modelMapper;
    }


    @Autowired
    public void setApplianceRepository(ApplianceRepository applianceRepository) {
        this.applianceRepository = applianceRepository;
    }
    @Loggable
    @Override
    public List<ManufacturerDTO> findAll() {
        log.info("🏭 Отримання списку виробників");
        return manufacturerRepository.findAll()
                .stream()
                .map(m -> modelMapper.map(m, ManufacturerDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public ManufacturerDTO findById(Long id) {
        Manufacturer manufacturer = manufacturerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Manufacturer not found with id " + id));
        return modelMapper.map(manufacturer, ManufacturerDTO.class);
    }

    @Loggable
    @Override
    public ManufacturerDTO save(ManufacturerDTO dto) {
        log.info("💾 Збереження виробника: {}", dto.getName());
        Manufacturer manufacturer = modelMapper.map(dto, Manufacturer.class);
        Manufacturer saved = manufacturerRepository.save(manufacturer);
        return modelMapper.map(saved, ManufacturerDTO.class);
    }

    @Loggable
    @Override
    public void delete(Long id) {
        log.warn("❌ Видалення виробника id={}", id);
        if (applianceRepository.existsByManufacturerId(id)) {
            throw new IllegalStateException("Неможливо видалити виробника, бо на нього посилаються прилади!");
        }
        manufacturerRepository.deleteById(id);
    }
}