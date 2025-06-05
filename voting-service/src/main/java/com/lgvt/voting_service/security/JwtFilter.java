package com.lgvt.voting_service.security;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.lgvt.voting_service.service.JwtService;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {
  @Autowired
  private JwtService jwtService;

  @Autowired
  ApplicationContext context;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException, java.io.IOException {
    String authHeader = request.getHeader("Authorization");
    String token = null;
    String userName = null;

    if (authHeader != null && authHeader.startsWith("Bearer ")) {
      token = authHeader.substring(7);
      userName = jwtService.extractUserName(token);
    }

    if (userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {
      // Fetching the user details from the database >>> APPLY THE CHANGES OVER HERE
      // UserDetails userDetails =
      // context.getBean(CustomDetailsService.class).loadUserByUsername(userName);

      // if (jwtService.validateToken(token, userDetails)) {
      // // Creating token to pass to the UserNamePasswordAuthenticationFilter
      // UsernamePasswordAuthenticationToken authToken = new
      // UsernamePasswordAuthenticationToken(userDetails,
      // null,
      // userDetails.getAuthorities());

      // System.out.println(
      // "TALOP User Details: " + userDetails.getUsername() + " " +
      // userDetails.getAuthorities());

      // // Adding the request details in the auth token
      // authToken.setDetails(new
      // WebAuthenticationDetailsSource().buildDetails(request));

      // // Setting the token in the security context
      // SecurityContextHolder.getContext().setAuthentication(authToken);
      // }

      // Extract roles from JWT claims
      List<String> roles = jwtService.extractRoles(token);
      List<GrantedAuthority> authorities = roles.stream()
          .map(SimpleGrantedAuthority::new)
          .collect(Collectors.toList());

      // Build UserDetails or just use the username and authorities
      UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
          userName, null, authorities);

      authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
      SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    filterChain.doFilter(request, response);
  }

}
