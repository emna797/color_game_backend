package com.emna.demo.service;

import com.emna.demo.dto.AuthResponse;
import com.emna.demo.dto.LoginRequest;
import com.emna.demo.dto.RegisterRequest;

public interface AuthService {

    // Crée un nouvel utilisateur (rôle USER par défaut) et retourne un token
    AuthResponse register(RegisterRequest request);

    // Vérifie les identifiants et retourne un token si valides
    AuthResponse login(LoginRequest request);
}