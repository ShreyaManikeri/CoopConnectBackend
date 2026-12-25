package com.coop_connect.dtos;

import java.math.BigDecimal;

public record PendingWorkerResponseDto(

    Long workerId,
    String fullName,
    String email,
    String phone,
    String membershipId,
    String skills,
    BigDecimal baseRate

) {}