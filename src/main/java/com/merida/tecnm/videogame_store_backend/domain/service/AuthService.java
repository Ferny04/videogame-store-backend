package com.merida.tecnm.videogame_store_backend.domain.service;

import com.merida.tecnm.videogame_store_backend.persistence.crud.UsuarioCrudRepository;
import com.merida.tecnm.videogame_store_backend.persistence.entity.Usuario;
import com.merida.tecnm.videogame_store_backend.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

@Service
public class AuthService {

    private final UsuarioCrudRepository usuarios;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final String dummyHash;

    public AuthService(UsuarioCrudRepository usuarios, BCryptPasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        // Perform a BCrypt check even when the username does not exist.
        byte[] randomBytes = new byte[32];
        new SecureRandom().nextBytes(randomBytes);
        dummyHash = passwordEncoder.encode(Base64.getEncoder().encodeToString(randomBytes));
    }

    public Optional<String> login(String username, String password) {
        Optional<Usuario> usuario = usuarios.findById(username);
        String passwordHash = usuario.map(Usuario::getPasswordHash).orElse(dummyHash);
        if (!passwordEncoder.matches(password, passwordHash)) {
            return Optional.empty();
        }
        return usuario.map(account -> jwtUtil.generateToken(username));
    }
}
