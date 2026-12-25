package com.coop_connect.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {
	private final CustomJwtVerificationFilter customFiter;
	
/*
 * Declare a spring bean to customize the entry point of the Spring Security - Spring sec filter chain
 */
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http)
	{
		/*HttpSecurity -builder | provider for  SecurityFilterChain
		 */
		//1. Disable CSRF protection
		http.csrf(csrf -> csrf.disable());
		//2. Disable HttpSession creation(to tell Spring security - not to use HttpSession object to get authentication details)
		http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		//3. Configure authorization rules
		//3.1 Allow public access to swagger end points
		http.authorizeHttpRequests(request -> 
		request.requestMatchers("/v3/api-docs/**","/swagger-ui/**","/users/encrypt-passwords")
		.permitAll()
		//3.2 Allow public access to - getting company details
		.requestMatchers(HttpMethod.POST,"/customers/register").permitAll() 
		.requestMatchers(HttpMethod.POST,"/societies/register").permitAll() 
		.requestMatchers(HttpMethod.POST, "/workers/register").permitAll()
		.requestMatchers("/workers/pending",
                "/workers/*/approve",
                "/workers/*/reject")
.hasAuthority("ROLE_SOCIETY_ADMIN")
.requestMatchers(
	    HttpMethod.GET, "/societies/pending"
	).hasAuthority("ROLE_FEDERATION_ADMIN")

	.requestMatchers(
	    HttpMethod.PATCH,
	    "/societies/*/approve",
	    "/societies/*/reject"
	).hasAuthority("ROLE_FEDERATION_ADMIN")
		// Allow public access to - any user 's signin
				.requestMatchers(HttpMethod.POST,"/users/signin").permitAll() 
		
		//3.3 Only candidate should be able to apply for jobs
//		.requestMatchers(HttpMethod.POST,"/job-applications")
//		.hasRole("CANDIDATE")
		//3.4 Only admin should be able to add company
//		.requestMatchers(HttpMethod.POST,"/companies")
//		.hasRole("ADMIN")
		//3.5 Only company should be able to update company
//				.requestMatchers(HttpMethod.PUT,"/companies")
//				.hasRole("COMPANY")
				//3.6 any other remaining request needs - authentication
				.anyRequest().authenticated()
				
				);
		//add custom jwt filter before 1st auth security filter
		http.addFilterBefore(customFiter, UsernamePasswordAuthenticationFilter.class);
		
		return http.build();//returns configured spring sec filter chain
		
	}
	/*
	 * Configure BcryptPasswordEncoder as a spring bean
	 * - to provide default password encoder
	 */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	/*
	 * Configure Spring sec supplied AuthenticationManager as a spring bean 
	 * - so that it can be injected as a dependency in other spring bean (UserService)
	 * Use AuthenticationConfiguration - as a method argument to get auth manager
	 */
	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
		return config.getAuthenticationManager();
	}
}
