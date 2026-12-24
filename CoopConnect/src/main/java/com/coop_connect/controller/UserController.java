package com.coop_connect.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coop_connect.dtos.AuthReq;
import com.coop_connect.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
	private final UserService userService;

	/*
	 * Add end point to encrpt (one way hash ) all user's passwords
	 * - temp solution
	 * - actually will be done during user registration
	 */
	@PatchMapping("/encrypt-passwords")
	public ResponseEntity<?> encryptUserpasswords() {
		return ResponseEntity.ok()
				.body(userService.encryptPasswords());
	}
	/*
	 * Desc - User Sign in
	 * URI - /users/signin
	 * Method - POST
	 * Payload - Auth req DTO
	 * Successful resp - JWT
	 * Error Resp - SC 401
	 */
	@PostMapping("/signin")
	public ResponseEntity<?> signIn(@RequestBody @Valid AuthReq request)
	{
		log.info("in user controller sign in {}",request);
		return ResponseEntity.ok(
				userService.signIn(request));
	}
	

}
