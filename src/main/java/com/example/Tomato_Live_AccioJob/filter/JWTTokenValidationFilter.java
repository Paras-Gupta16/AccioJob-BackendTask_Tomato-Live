package com.example.Tomato_Live_AccioJob.filter;

import java.io.IOException;

import com.example.Tomato_Live_AccioJob.constraints.ApplicationConstants;
import com.example.Tomato_Live_AccioJob.service.JWTService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

@AllArgsConstructor
public class JWTTokenValidationFilter extends OncePerRequestFilter {

    private final JWTService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String jwt = request.getHeader(ApplicationConstants.JWT_HEADER);

        if(jwt == null || jwt.isBlank()){
            filterChain.doFilter(request,response);
            return;
        }

        if(jwt.startsWith("Bearer ")){
            jwt = jwt.substring(7);
        }

        try{
            Claims claims = jwtService.jwtVerification(jwt);
            String email = String.valueOf(claims.get("username"));
            String authority = String.valueOf(claims.get("authority"));

            Authentication authentication = new UsernamePasswordAuthenticationToken(email,
                    null,
                    AuthorityUtils.commaSeparatedStringToAuthorityList(authority));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request,response);

        }catch (Exception e){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid or expired token\"}");
        }
    }
}
