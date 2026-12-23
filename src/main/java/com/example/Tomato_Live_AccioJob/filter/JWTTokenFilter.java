package com.example.Tomato_Live_AccioJob.filter;

import java.io.IOException;

import com.example.Tomato_Live_AccioJob.constraints.ApplicationConstants;
import com.example.Tomato_Live_AccioJob.service.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

@RequiredArgsConstructor
public class JWTTokenFilter extends OncePerRequestFilter {

    private final JWTService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication!=null){
            String jwt = jwtService.generateToken(authentication);
            response.setHeader(ApplicationConstants.JWT_HEADER,jwt);
        }
        filterChain.doFilter(request,response);
    }
}
