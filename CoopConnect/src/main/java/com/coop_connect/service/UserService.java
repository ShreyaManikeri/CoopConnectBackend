package com.coop_connect.service;

import com.coop_connect.dtos.AuthReq;
import com.coop_connect.dtos.AuthResp;
import com.coop_connect.dtos.CustomerRegisterRequest;



public interface UserService {
	String encryptPasswords();

	
	AuthResp signIn(AuthReq request);
	
	
	String registerCustomer(CustomerRegisterRequest request);
	
	
}
