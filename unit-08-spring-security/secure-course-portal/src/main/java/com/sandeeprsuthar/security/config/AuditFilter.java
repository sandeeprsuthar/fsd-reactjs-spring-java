package com.sandeeprsuthar.security.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Our own filter inside the security filter chain (Intercepting Filter / chain of responsibility pattern):
 * it runs AFTER authentication, reads the SecurityContext, lets the request continue with chain.doFilter(),
 * and then logs the final status code. Every request is audited without touching any controller.
 * Author: sandeeprsuthar
 */
public class AuditFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(AuditFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String who = auth == null ? "anonymous" : auth.getName();
        chain.doFilter(request, response);                         // pass the request to the next filter
        log.info("AUDIT {} {} by {} -> {}", request.getMethod(), request.getRequestURI(), who, response.getStatus());
    }
}
