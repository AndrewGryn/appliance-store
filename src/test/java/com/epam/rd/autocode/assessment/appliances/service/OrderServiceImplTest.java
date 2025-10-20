package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.OrderDTO;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrdersRepository ordersRepository;
    @Mock private ModelMapper mapper;

    @InjectMocks private OrderServiceImpl orderService;

    @Test
    void findAll_ShouldReturnList() {
        Orders o = new Orders();
        o.setId(1L);
        OrderDTO dto = new OrderDTO();
        dto.setId(1L);

        when(ordersRepository.findAll()).thenReturn(List.of(o));
        when(mapper.map(o, OrderDTO.class)).thenReturn(dto);

        List<OrderDTO> result = orderService.findAll();
        assertEquals(1, result.size());
    }

    @Test
    void findById_ShouldThrow_WhenNotFound() {
        when(ordersRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> orderService.findById(9L));
    }

    @Test
    void approveOrder_ShouldSetApprovedTrue() {
        Orders order = new Orders();
        order.setId(1L);
        order.setApproved(false);

        when(ordersRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.approveOrder(1L);

        assertTrue(order.getApproved());
        verify(ordersRepository, times(1)).save(order);
    }
    @Test
    void save_ShouldMapAndSaveOrder() {
        OrderDTO dto = new OrderDTO();
        dto.setId(1L);
        Orders entity = new Orders();
        entity.setId(1L);

        when(mapper.map(dto, Orders.class)).thenReturn(entity);
        when(ordersRepository.save(entity)).thenReturn(entity);

        orderService.save(dto);

        verify(ordersRepository, times(1)).save(entity);
    }

    @Test
    void approveOrder_ShouldThrow_WhenOrderNotFound() {
        when(ordersRepository.findById(10L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> orderService.approveOrder(10L));
    }
}
