package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository orderRepository;
    private final ModelMapper mapper;

    @Override
    public List<OrderDTO> findAll() {
        return orderRepository.findAll().stream()
                .map(order -> mapper.map(order, OrderDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public OrderDTO findById(Long id) {
        return orderRepository.findById(id)
                .map(order -> mapper.map(order, OrderDTO.class))
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Override
    public OrderDTO save(OrderDTO dto) {
        Orders order = mapper.map(dto, Orders.class);
        orderRepository.save(order);
        return dto;
    }

    @Override
    public void delete(Long id) {
        orderRepository.deleteById(id);
    }

    @Override
    public Page<OrderDTO> findAllPaged(String keyword, Pageable pageable) {
        Page<Orders> page;
        if (keyword != null && !keyword.trim().isEmpty()) {
            page = orderRepository.findByClientNameContainingIgnoreCase(keyword, pageable);
        } else {
            page = orderRepository.findAll(pageable);
        }
        return page.map(order -> mapper.map(order, OrderDTO.class));
    }

    @Override
    public void approveOrder(Long id) {
        Orders order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setApproved(true);
        orderRepository.save(order);
    }
}