package com.coop_connect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coop_connect.entities.User;

public interface UserRepository extends JpaRepository<User,Long> {
//add derived finder to authenticate user
	Optional<User> findByEmail(String em);
	
	boolean existsByEmail(String email);

	boolean existsByPhone(String phone);
}
