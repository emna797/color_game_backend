package com.emna.demo.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

    public String generateToken(String username, String role) {
        return JWT.create()
                .withSubject(username)
                .withArrayClaim("roles", new String[]{role})
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + SecParams.EXPIRATION))
                .sign(Algorithm.HMAC256(SecParams.SECRET));
    }
}