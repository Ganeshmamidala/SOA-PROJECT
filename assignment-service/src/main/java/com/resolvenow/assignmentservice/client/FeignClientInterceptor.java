package com.resolvenow.assignmentservice.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.resolvenow.assignmentservice.security.JwtUtil;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

    private final JwtUtil jwtUtil;

    public FeignClientInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void apply(RequestTemplate template) {
        // Authenticate inter-service calls with signed system token
        String serviceToken = jwtUtil.generateToken("assignment-service", "ADMIN", 0L);
        template.header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceToken);
    }
}
