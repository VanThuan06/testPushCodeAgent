package com.newmenstore.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Email(message = "Email không hợp lệ")
    @NotBlank(message = "Email không được để trống")
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Column(nullable = false)
    private String password; // Mật khẩu mã hóa BCrypt

    @NotBlank(message = "Họ tên không được để trống")
    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String role; // ROLE_ADMIN, ROLE_STAFF, ROLE_CUSTOMER
}
