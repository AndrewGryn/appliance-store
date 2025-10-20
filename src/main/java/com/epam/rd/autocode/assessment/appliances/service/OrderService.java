package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {
    List<OrderDTO> findAll();
    OrderDTO findById(Long id);
    OrderDTO save(OrderDTO dto);
    void delete(Long id);
    Page<OrderDTO> findAllPaged(String keyword, Pageable pageable);
    public void approveOrder(Long id);

}
