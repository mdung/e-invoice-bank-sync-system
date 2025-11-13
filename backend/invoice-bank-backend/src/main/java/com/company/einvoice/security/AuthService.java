package com.company.einvoice.security;

import com.company.einvoice.audit.AuditLog;
import com.company.einvoice.audit.AuditLogRepository;
import com.company.einvoice.security.dto.LoginRequest;
import com.company.einvoice.security.dto.LoginResponse;
import com.company.einvoice.user.User;
import com.company.einvoice.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    
    @Transactional
    public LoginResponse login(LoginRequest request, String ipAddress, String userAgent) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            
            String token = tokenProvider.generateToken(
                    user.getUsername(),
                    user.getId(),
                    user.getTenant().getId(),
                    user.getRole().name()
            );
            String refreshToken = tokenProvider.generateRefreshToken(user.getUsername());
            
            // Audit log
            auditLogRepository.save(AuditLog.builder()
                    .user(user)
                    .action("LOGIN")
                    .entityType("USER")
                    .entityId(user.getId())
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .build());
            
            return LoginResponse.builder()
                    .token(token)
                    .refreshToken(refreshToken)
                    .username(user.getUsername())
                    .role(user.getRole().name())
                    .tenantId(user.getTenant().getId())
                    .tenantName(user.getTenant().getName())
                    .build();
        } catch (Exception e) {
            // Log failed login attempt
            auditLogRepository.save(AuditLog.builder()
                    .action("LOGIN_FAILED")
                    .entityType("USER")
                    .newValue("username: " + request.getUsername())
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .build());
            throw new RuntimeException("Invalid username or password", e);
        }
    }
}

