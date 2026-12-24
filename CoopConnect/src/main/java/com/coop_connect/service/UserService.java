package com.coop_connect.service;

import com.coop_connect.dtos.AuthReq;
import com.coop_connect.dtos.AuthResp;



public interface UserService {
	String encryptPasswords();

	
	AuthResp signIn(AuthReq request);
}
