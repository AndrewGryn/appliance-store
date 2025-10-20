package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDTO;
import java.util.List;

public interface ManufacturerService {
    List<ManufacturerDTO> findAll();
    ManufacturerDTO findById(Long id);
    ManufacturerDTO save(ManufacturerDTO dto);
    void delete(Long id);
}