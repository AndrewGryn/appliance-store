package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDTO;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;

    @Loggable
    @Override
    public List<EmployeeDTO> findAll() {
        log.info("👥 Отримання всіх працівників");
        return employeeRepository.findAll()
                .stream()
                .map(e -> modelMapper.map(e, EmployeeDTO.class))
                .collect(Collectors.toList());
    }

    @Loggable
    @Override
    public EmployeeDTO findById(Long id) {
        log.info("🔍 Пошук працівника за ID {}", id);
        return employeeRepository.findById(id)
                .map(e -> modelMapper.map(e, EmployeeDTO.class))
                .orElseThrow(() -> new RuntimeException("Працівника не знайдено"));
    }

    @Loggable
    @Override
    public EmployeeDTO save(EmployeeDTO dto) {
        log.info("💾 Збереження працівника {}", dto.getName());
        Employee employee = modelMapper.map(dto, Employee.class);
        return modelMapper.map(employeeRepository.save(employee), EmployeeDTO.class);
    }

    @Loggable
    @Override
    public EmployeeDTO update(EmployeeDTO dto) {
        log.info("✏️ Оновлення працівника {}", dto.getName());
        Employee employee = modelMapper.map(dto, Employee.class);
        return modelMapper.map(employeeRepository.save(employee), EmployeeDTO.class);
    }

    @Loggable
    @Override
    public void deleteById(Long id) {
        log.info("🗑 Видалення працівника ID {}", id);
        employeeRepository.deleteById(id);
    }
}