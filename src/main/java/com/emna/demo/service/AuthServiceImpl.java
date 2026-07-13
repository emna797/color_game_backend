package com.emna.demo.service;

import com.emna.demo.dto.AuthResponse;
import com.emna.demo.dto.LoginRequest;
import com.emna.demo.dto.RegisterRequest;
import com.emna.demo.model.Role;
import com.emna.demo.model.User;
import com.emna.demo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public AuthResponse register(RegisterRequest request) {

        // 1. Vérifier que le username n'existe pas déjà
        if (userService.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Ce nom d'utilisateur existe déjà");
        }

        // 2. Vérifier que l'email n'existe pas déjà
        if (userService.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Cet email existe déjà");
        }

        // 3. Construire le nouvel utilisateur
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // JAMAIS de mot de passe en clair
        user.setRole(Role.USER); // rôle par défaut à l'inscription
        user.setCreatedAt(LocalDateTime.now());

        // 4. Sauvegarder en base
        userService.saveUser(user);

        // 5. Générer un token JWT pour connecter directement l'utilisateur après inscription
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        // 1. Chercher l'utilisateur par username OU email 
        User user = userService.findByUsernameOrEmail(request.getIdentifier())
                .orElseThrow(() -> new RuntimeException("Identifiants invalides"));

        // 2. Vérifier le mot de passe : on compare le mot de passe saisi (en clair)
        //    avec le hash BCrypt stocké en base
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Identifiants invalides");
        }

        // 3. Si tout est valide : générer et retourner le token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }
}