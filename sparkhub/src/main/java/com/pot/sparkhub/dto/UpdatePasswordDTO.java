package com.pot.sparkhub.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdatePasswordDTO {

    @NotEmpty(message = "Mật khẩu cũ không được trống")
    private String oldPassword;

    @NotEmpty(message = "Mật khẩu mới không được trống")
    @Size(min = 6, message = "Mật khẩu mới phải có ít nhất 6 ký tự")
    private String newPassword;
}