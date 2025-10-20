package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ApplianceService {
    List<ApplianceDTO> findAll();
    ApplianceDTO findById(Long id);
    ApplianceDTO save(ApplianceDTO dto);
    void delete(Long id);
    Page<ApplianceDTO> searchAppliances(String keyword, int page, int size, String sortField, String sortDir);
}