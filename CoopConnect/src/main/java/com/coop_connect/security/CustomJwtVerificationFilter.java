//package com.coop_connect.security;
//
//import java.io.IOException;
//import java.util.List;
//
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import io.jsonwebtoken.Claims;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Component
//@Slf4j
//@RequiredArgsConstructor
//public class CustomJwtVerificationFilter extends OncePerRequestFilter {
//	private final JwtUtils jwtUtils;
//
//	// spring security invokes doFilterInternal - once per every request
//	@Override
//	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//			throws ServletException, IOException {
//		try {
//			// 1. Get request authorization header's value
//			String authHeaderValue = request.getHeader("Authorization");
//			// 2. Get JWT - if it exists
//			if (authHeaderValue != null && authHeaderValue.startsWith("Bearer ")) {
//				String jwt = authHeaderValue.substring(7);
//				log.info("jwt found {} now validate ", jwt);
//				Claims claims = jwtUtils.verifyJwt(jwt);
//				log.info("verification success , extract claims & save it in a DTO");
//				// dto
//				JwtDTO dto = new JwtDTO(claims.get("user_id", Long.class), claims.get("user_role", String.class));
//				// create auth resp object
//				/*
//				 * UsernamePasswordAuthenticationToken(Object principal, Object credentials ,
//				 * Collection<GrantedAuthority> collection)
//				 */
//				UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(dto, null,
//						List.of(new SimpleGrantedAuthority(dto.role())));
//				// save this under spring security context holder
//				SecurityContextHolder.getContext().setAuthentication(token);
//
//			} else {
//				log.info("no JWT found in auth header");
//			}
//			// continue with remaining filter chain -> D.S
//			filterChain.doFilter(request, response);
//
//		} catch (Exception e) {
//			// jwt verification failed
//			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//			response.getWriter().print("Can't access the secured end point");
//
//		}
//	}
//
//}

package com.coop_connect.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class CustomJwtVerificationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeaderValue = request.getHeader("Authorization");

        if (authHeaderValue != null &&
                authHeaderValue.startsWith("Bearer ")) {

            try {
                // 1. Extract JWT
                String jwt = authHeaderValue.substring(7);

                // 2. Verify JWT and extract claims
                Claims claims = jwtUtils.verifyJwt(jwt);

                // 3. Create JwtDTO
                JwtDTO dto = new JwtDTO(
                        claims.get("user_id", Long.class),
                        claims.get("user_role", String.class)
                );

                // 4. Create authentication object
                UsernamePasswordAuthenticationToken token =
                        new UsernamePasswordAuthenticationToken(
                                dto,
                                null,
                                List.of(new SimpleGrantedAuthority(dto.role()))
                        );

                // 5. Save authentication in SecurityContext
                SecurityContextHolder.getContext()
                        .setAuthentication(token);

                log.info("JWT authentication successful");

            } catch (Exception e) {

                // JWT verification failed
                SecurityContextHolder.clearContext();

                log.warn("JWT verification failed");

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid or expired JWT"
                );

                return;
            }
        }

        // 6. Continue the remaining filter chain
        // Keep this OUTSIDE the try-catch block
        filterChain.doFilter(request, response);
    }
}

