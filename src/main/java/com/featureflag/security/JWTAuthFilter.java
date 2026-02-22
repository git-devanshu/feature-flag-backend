package com.featureflag.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.featureflag.exception.UserNotFoundException;
import com.featureflag.model.User;
import com.featureflag.repository.UserRepository;
import com.featureflag.exception.ActionNotAllowedException;
import com.featureflag.service.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;


@Component
@RequiredArgsConstructor
public class JWTAuthFilter extends OncePerRequestFilter {
    private final JWTService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (request.getServletPath().startsWith("/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        String userId = jwtService.extractUserId(token);
        String role = jwtService.extractRole(token);

        if (userId == null || role == null) {
            throw new ActionNotAllowedException("You do not have access");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(()-> new UserNotFoundException("User does not exist"));

        if (!user.getIsActive()){
            throw new ActionNotAllowedException("Your account is blocked by System Admin");
        }

        // attach this to request object context if not already present
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            var authorities = Collections.singletonList(new SimpleGrantedAuthority(role));
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userId, null, authorities);
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }
}
