package com.epam.rd.autocode.assessment.appliances.dto;


import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRowDTO {
    private Long id;
    private Long number;
    private Long applianceId;
    private BigDecimal amount;
}