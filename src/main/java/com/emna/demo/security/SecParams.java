package com.emna.demo.security;

public interface SecParams {
    String SECRET = "maCleSecreteTresLonguePourJWT2024ColorGameApp";
    String PREFIX = "Bearer ";
    long EXPIRATION = 86400000; // 24h en millisecondes
}