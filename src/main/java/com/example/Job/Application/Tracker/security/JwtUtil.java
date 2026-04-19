package com.example.Job.Application.Tracker.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.lang.Object;
import java.util.Date;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private Long expiration;

    public String generateToken(UserDetails userDetails)
    {

        Map<String,Object> claims=new HashMap<>();
        return buildToken(claims,userDetails.getUsername());
    }

    private String buildToken(Map<String, Object> claims, String username) {
        return Jwts.builder().claims(claims).subject(username).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+expiration)).signWith(generateSignKey(),SignatureAlgorithm.HS256).compact();
    }

    private SecretKey generateSignKey() {

        byte [] KeyByte= Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(KeyByte);
    }

    public boolean isTokenVaild(String token, UserDetails userDetails)
    {
        String email=extractEmail(token);

        return email.equals(userDetails.getUsername())&&!isTokenExpired(token);
    }


    public String extractEmail(String token) {

        return extractClaims(token, Claims::getSubject);
    }

    private <T> T extractClaims(String token, Function<Claims, T> claimsResolver) {

        final Claims claims=extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser().verifyWith(generateSignKey()).build().parseSignedClaims(token).getPayload();
    }


    private boolean isTokenExpired(String token) {

        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {

        return extractClaims(token,Claims::getExpiration);
    }

//    public String generateToken(UserDetails userDetails)
//    {
//        Map<String, Object>claims=new HashMap<>();
//
//        return Jwts.builder().
//                claims(claims).
//                subject(userDetails.getUsername())
//                .issuedAt(new Date()).
//                expiration(new Date(System.currentTimeMillis() + expiration)).
//                signWith(getSignKey(), SignatureAlgorithm.ES256).
//                compact();
//
//    }
//
//    private SecretKey getSignKey() {
//
//        byte[]keyBytes=java.util.HexFormat.of().parseHex(secret);
//        return Keys.hmacShaKeyFor(keyBytes);
//    }
//
//    public String extractEmail(String email)
//    {
//        return Jwts.parser().verifyWith(getSignKey()).build().parseSignedClaims(email).getPayload().getSubject();
//    }
//
//    public boolean isTokenVaild(String token,UserDetails userDetails)
//    {
//        String email=extractEmail(token);
//        return email.equals(userDetails.getUsername())&&!Tokenexpired(token);
//
//    }
//
//    private boolean Tokenexpired(String token) {
//
//        Date expiry=Jwts.parser().verifyWith(getSignKey()).build().parseSignedClaims(token).getPayload().getExpiration();
//        return expiry.before(new Date());
//    }
}
