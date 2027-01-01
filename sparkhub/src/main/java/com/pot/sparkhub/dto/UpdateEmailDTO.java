package com.pot.sparkhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UpdateEmailDTO {

    @NotEmpty(message = "Email không được trống")
    @Email(message = "Email không đúng định dạng")
    private String email;
}