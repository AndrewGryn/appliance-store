package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final ModelMapper modelMapper;

    @Loggable
    @Override
    public List<ApplianceDTO> findAll() {
        log.info("📋 Отримання всіх приладів");
        return applianceRepository.findAll()
                .stream()
                .map(appliance -> modelMapper.map(appliance, ApplianceDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public ApplianceDTO findById(Long id) {
        Appliance appliance = applianceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Appliance not found with id " + id));
        return modelMapper.map(appliance, ApplianceDTO.class);
    }
    @Loggable
    @Override
    public ApplianceDTO save(ApplianceDTO dto) {
        log.info("🔧 Збереження техніки: {}", dto.getName());
        Appliance appliance = modelMapper.map(dto, Appliance.class);

        if (dto.getManufacturer() != null && dto.getManufacturer().getId() != null) {
            Manufacturer manufacturer = manufacturerRepository.findById(dto.getManufacturer().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Manufacturer not found"));
            appliance.setManufacturer(manufacturer);
        }

        Appliance saved = applianceRepository.save(appliance);
        log.debug("Saving appliance: {}", dto.getName());
        return modelMapper.map(saved, ApplianceDTO.class);
    }

    @Loggable
    @Override
    public void delete(Long id) {
        log.warn("🗑️ Видалення приладу з id={}", id);
        applianceRepository.deleteById(id);
    }

    @Override
    public Page<ApplianceDTO> searchAppliances(String keyword, int page, int size, String sortField, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortField).ascending() : Sort.by(sortField).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Appliance> appliancePage;
        if (keyword != null && !keyword.isEmpty()) {
            appliancePage = applianceRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else {
            appliancePage = applianceRepository.findAll(pageable);
        }

        return appliancePage.map(appliance -> modelMapper.map(appliance, ApplianceDTO.class));
    }
}