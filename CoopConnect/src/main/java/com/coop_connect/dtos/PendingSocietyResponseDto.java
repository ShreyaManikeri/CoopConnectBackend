//package com.coop_connect.dtos;
//
//public enum PendingSocietyResponseDto {
//
//}
package com.coop_connect.dtos;

public record PendingSocietyResponseDto(
    Long societyId,
    String name,
    String registrationNumber,
    String city,
    String pincode
) {}