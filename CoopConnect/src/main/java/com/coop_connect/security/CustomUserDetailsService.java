package com.coop_connect.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coop_connect.entities.User;
import com.coop_connect.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
//	private final LoginDetailsRepository repo;


private final UserRepository repo;
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

		User details = repo.findByEmail(email)
//		LoginDetails details = repo.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User by supplied email doesn't exist!!!!"));
		return new CustomUserDetails(details);
	}
}
