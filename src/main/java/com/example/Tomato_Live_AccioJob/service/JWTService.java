package com.example.Tomato_Live_AccioJob.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import com.example.Tomato_Live_AccioJob.constraints.ApplicationConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JWTService {

    private static final long EXPIRATION_MS = 30_000_000L;
    private final Environment env;

    private SecretKey secretKey(){
        String secret = env.getProperty("jwt.secret",
                env.getProperty(ApplicationConstants.JWT_SECRET_KEY, ApplicationConstants.JWT_SECRET_DEFAULT_VALUE));
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Authentication authentication){
        return Jwts.builder()
                   .issuer("Paras")
                   .subject("JWT-Token")
                   .claim("username",authentication.getName())
                   .claim("authority",authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(",")))
                   .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+EXPIRATION_MS))
                   .signWith(secretKey())
                   .compact();
    }

    public Claims jwtVerification(String jwtToken){
        return Jwts.parser()
                   .verifyWith(secretKey())
                   .build()
                   .parseSignedClaims(jwtToken)
                   .getPayload();
    }

}
