package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplianceDTO {

    private Long id;

    @NotBlank(message = "{appliance.name.not.blank}")
    private String name;

    @NotBlank(message = "{appliance.model.not.blank}")
    private String model;

    @NotNull(message = "{appliance.category.not.null}")
    private Category category;

    @NotNull(message = "{appliance.powerType.not.null}")
    private PowerType powerType;

    @NotNull(message = "{appliance.manufacturer.not.null}")
    private Manufacturer manufacturer;

    @NotBlank(message = "{appliance.characteristic.not.blank}")
    private String characteristic;

    private String description;

    @NotNull(message = "{appliance.power.not.null}")
    @Min(value = 1, message = "{appliance.power.min}")
    private Integer power;

    @NotNull(message = "{appliance.price.not.null}")
    @Min(value = 1, message = "{appliance.price.min}")
    private BigDecimal price;
}