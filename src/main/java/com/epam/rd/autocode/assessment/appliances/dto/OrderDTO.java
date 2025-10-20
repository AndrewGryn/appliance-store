package com.epam.rd.autocode.assessment.appliances.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

    private Long id;

    @NotNull(message = "{order.number.required}")
    @Positive(message = "{order.number.positive}")
    private Long number;

    private Boolean approved;

    @NotNull(message = "{order.client.required}")
    private ClientDTO client;

    @NotNull(message = "{order.employee.required}")
    private EmployeeDTO employee;


}