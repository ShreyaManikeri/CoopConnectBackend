package com.coop_connect.dtos;

import jakarta.validation.constraints.NotBlank;

public record AuthReq(@NotBlank String email,
		@NotBlank String password
		) {

}
