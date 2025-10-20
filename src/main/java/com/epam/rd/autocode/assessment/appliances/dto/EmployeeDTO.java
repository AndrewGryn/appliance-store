package com.epam.rd.autocode.assessment.appliances.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;


@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EmployeeDTO {

    private Long id;

    @NotBlank(message = "{user.name.not.blank}")
    private String name;

    @NotBlank(message = "{user.email.not.blank}")
    @Email(message = "{user.email.invalid}")
    private String email;

    @NotBlank(message = "{user.password.not.blank}")
    @Size(min = 6, message = "{user.password.short}")
    private String password;

    @NotBlank(message = "{employee.department.not.blank}")
    private String department;
}