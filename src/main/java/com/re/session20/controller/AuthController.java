package com.re.session20.controller;

import com.re.session20.model.dto.request.LoginRequest;
import com.re.session20.model.dto.response.JwtResponse;
import com.re.session20.model.entity.AuthSession;
import com.re.session20.model.entity.FanAccount;
import com.re.session20.repository.AuthSessionRepository;
import com.re.session20.repository.FanAccountRepository;
import com.re.session20.security.jwt.JwtProvider;
import com.re.session20.security.princical.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/concert/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final FanAccountRepository fanAccountRepository;
    private final AuthSessionRepository authSessionRepository;
    private final JwtProvider jwtProvider;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        FanAccount fan = fanAccountRepository.findByEmail(request.getEmail()).orElseThrow();

        String accessToken = jwtProvider.generateAccessToken(userDetails);
        String refreshToken = jwtProvider.generateRefreshToken(fan.getEmail());


        AuthSession session = AuthSession.builder()
                .refreshTokenValue(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .fan(fan)
                .build();
        authSessionRepository.save(session);

        return ResponseEntity.ok(JwtResponse.builder()
                .access_token(accessToken)
                .refresh_token(refreshToken)
                .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            FanAccount fan = fanAccountRepository.findByEmail(userDetails.getUsername()).orElseThrow();


            List<AuthSession> activeSessions = authSessionRepository.findByFanIdAndIsRevokedFalse(fan.getId());
            activeSessions.stream().forEach(session -> {
                session.setRevoked(true);
                authSessionRepository.save(session);
            });
        }


        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Dang xuat va vo hieu hoa phien lam viec thanh cong!");
    }
}