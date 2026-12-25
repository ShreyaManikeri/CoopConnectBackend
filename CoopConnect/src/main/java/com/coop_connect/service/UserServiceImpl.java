package com.coop_connect.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coop_connect.dtos.AuthReq;
import com.coop_connect.dtos.AuthResp;
import com.coop_connect.dtos.CustomerRegisterRequest;
import com.coop_connect.entities.User;
import com.coop_connect.enums.UserRole;
import com.coop_connect.repository.UserRepository;
import com.coop_connect.security.CustomUserDetails;
import com.coop_connect.security.JwtUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
//	private final LoginDetailsRepository repo;
	
	private final UserRepository repo;
	private final PasswordEncoder encoder;
	//Spring security supplied AuthenticationManager
	private final AuthenticationManager authManager;
	private final JwtUtils jwtUtils;

	@Override
	public String encryptPasswords() {
		repo.findAll().
		forEach(user -> 
		user.setPassword(encoder.encode(user.getPassword())));
		return "password encrypted !!!";
	}

	@Override
	public AuthResp signIn(AuthReq request) {
		// 1. create object of UsernamePasswordAuthenticationToken(String principal(username|email), String credentials(password) to store incoming user details
		UsernamePasswordAuthenticationToken authToken=new UsernamePasswordAuthenticationToken(request.email(), request.password());
		log.info("Before calling authenticate {}",authToken.isAuthenticated());//f
		//2. Invoke AuthenticationManager's authenticate(authToken)
		Authentication authenticationResp = authManager.authenticate(authToken);
		log.info("After calling authenticate {} {}",authenticationResp.isAuthenticated(),authenticationResp.getPrincipal());//t , toString of CustomUserDetails
		CustomUserDetails userDetails=(CustomUserDetails) authenticationResp.getPrincipal();
		return new AuthResp(jwtUtils.generateJwt(userDetails.getDetails()), "Successful authentication!");
	}
	

	@Override
	public String registerCustomer(CustomerRegisterRequest request) {

	    if (repo.existsByEmail(request.email())) {
	        throw new RuntimeException("Email already registered");
	    }

	    if (repo.existsByPhone(request.phone())) {
	        throw new RuntimeException("Phone already registered");
	    }

	    User user = new User();

	    user.setFullName(request.fullName());
	    user.setEmail(request.email());
	    user.setPhone(request.phone());

	    user.setPassword(encoder.encode(request.password()));

	    user.setRole(UserRole.ROLE_CUSTOMER);

	    repo.save(user);

	    return "Customer registered successfully!";
	}
}
