package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {


    private Long id;

    @NotBlank(message = "{user.name.not.blank}")
    @Size(min = 2, max = 50, message = "Ім'я має містити від 2 до 50 символів")
    private String name;

    @NotBlank(message = "{user.email.not.blank}")
    @Email(message = "{user.email.invalid}")
    private String email;

    @NotBlank(message = "{user.password.not.blank}")
    @Size(min = 4, max = 100, message = "Пароль має містити щонайменше 4 символи")
    private String password;

    @Pattern(
            regexp = "\\d{4}-\\d{4}-\\d{4}-\\d{4}",
            message = "Картка повинна мати формат XXXX-XXXX-XXXX-XXXX"
    )
    private String card;
}