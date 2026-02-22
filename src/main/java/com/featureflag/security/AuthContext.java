package com.featureflag.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthContext {

    public String getCurrentUserId(){
        return SecurityContextHolder.getContext().getAuthentication().getPrincipal().toString();
    }

    public String getCurrentUserRole(){
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No role available"))
                .getAuthority();
    }
}
