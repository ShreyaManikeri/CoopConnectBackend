//package com.coop_connect.dtos;
//
//public class WorkerRegisterRequest {
//
//}
package com.coop_connect.dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record WorkerRegisterRequest(

    @NotBlank
    String fullName,

    @NotBlank
    @Email
    String email,

    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$")
    String phone,

    @NotBlank
    @Size(min = 8)
    String password,

    @NotNull
    Long societyId,

    String membershipId,

    @NotBlank
    String skills,

    @NotNull
    @DecimalMin(value = "0.0")
    BigDecimal baseRate

) {}