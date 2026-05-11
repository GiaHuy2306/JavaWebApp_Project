package com.project.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegisterDTO {

    @NotBlank(message = "User name không được để trống")
    @Size(min = 4, max = 20, message = "User name phải từ 4 -> 20 kí tự")
    private String username;

    @NotBlank(message = "Họ và tên không được để trống")
    private String fullName;

    @Email(message = "Email ko đúng định dạng")
    @NotBlank(message = "Email ko được để trống")
    private String email;

    @NotBlank(message = "Mật khẩu ko được để trống")
    @Size(min = 6, message = "Mật khẩu phải >= 6 kí tự")
    private String password;

    @NotBlank(message = "Vui lòng xác nhận mật khẩu")
    private String confirmPassword;
}
