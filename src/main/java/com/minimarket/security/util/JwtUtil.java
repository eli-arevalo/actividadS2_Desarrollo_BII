package com.minimarket.security.util;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;


import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;


@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;


    private SecretKey getSigningKey(){
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    //generamos jwt
    public String generateToken(UserDetails userDetails){

        return Jwts.builder()
            .subject(userDetails.getUsername())
            .issuedAt(new Date())
            .expiration(
                new Date(
                System.currentTimeMillis() + expiration
                )
            )
            .signWith(getSigningKey())
            .compact();
    }

    //obtenemos username
    public String extractUsername(String token){
        return extractClaim(token, Claims::getSubject);
    }

    //obtenemos fecha de expiracion
    public Date extractExpiration(String token){
        return extractClaim(token, Claims::getExpiration);
    }

    //obtener claim especifico
    public <T> T extractClaim(
            String token,
            Function<Claims, T> claimsResolver) {

        final Claims claims = extractAllClaims(token);

        return claimsResolver.apply(claims);
    }

    //obtener todos los claims 
    private Claims extractAllClaims(String token){
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    //verificamos expiracion
    private boolean isTokenExpired(String token){
        return extractExpiration(token)
            .before(new Date());
    }

    //validamos jwt
    public boolean validateToken(String token, UserDetails userDetails){

        final String username = extractUsername(token);

        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    
    








}
