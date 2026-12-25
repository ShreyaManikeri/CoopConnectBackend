package com.coop_connect.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SocietyRegisterRequest(

    // Society details
    @NotBlank(message = "Society name is required")
    String name,

    @NotBlank(message = "Registration number is required")
    String registrationNumber,

    @NotBlank(message = "City is required")
    String city,

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[0-9]{6}$",
             message = "Pincode must contain 6 digits")
    String pincode,

    @NotNull(message = "Parent federation ID is required")
    Long parentSocietyId,

    // Society Admin details
    @NotBlank(message = "Admin name is required")
    String adminFullName,

    @NotBlank(message = "Admin email is required")
    @Email(message = "Invalid email")
    String adminEmail,

    @NotBlank(message = "Admin phone is required")
    @Pattern(regexp = "^[0-9]{10}$",
             message = "Phone must contain 10 digits")
    String adminPhone,

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    String adminPassword

) {}