package com.tourism.controller;

import com.tourism.entity.RefreshToken;
import com.tourism.payload.LoginRequest;
import com.tourism.security.JwtUtils;
import com.tourism.security.RefreshTokenService;
import com.tourism.repository.RefreshTokenRepository;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    // ✅ LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
    	
    	System.out.println("LOGIN API HIT"); // 👈 ADD THIS

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            String accessToken =
                    jwtUtils.generateJwtToken(request.getEmail());

            RefreshToken refreshToken =
                    refreshTokenService.createRefreshToken(request.getEmail());

            return ResponseEntity.ok(
                    Map.of(
                            "accessToken", accessToken,
                            "refreshToken", refreshToken.getToken()
                    )
            );

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401)
                    .body("Invalid email or password");
        }
    }

    // ✅ REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {

        String refreshToken = request.get("refreshToken");

        RefreshToken token = refreshTokenRepository
                .findByToken(refreshToken)
                .map(refreshTokenService::verifyExpiration)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        String newAccessToken =
                jwtUtils.generateJwtToken(token.getUser().getEmail());

        return ResponseEntity.ok(
                Map.of("accessToken", newAccessToken)
        );
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody Map<String, String> request) {

        String refreshToken = request.get("refreshToken");

        refreshTokenService.deleteByToken(refreshToken);

        return ResponseEntity.ok(
                Map.of("message", "Logged out successfully")
        );
    }

}
