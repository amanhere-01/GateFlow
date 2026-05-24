package com.gateflow.authservice.service;

import com.gateflow.authservice.dto.*;
import com.gateflow.authservice.entity.Tenant;
import com.gateflow.authservice.entity.TenantStatus;
import com.gateflow.authservice.exception.InvalidCredentialsException;
import com.gateflow.authservice.exception.TenantAlreadyExistsException;
import com.gateflow.authservice.repository.TenantRepository;
import com.gateflow.authservice.security.JwtService;
import com.gateflow.authservice.security.TenantUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (tenantRepository.existsByEmail(request.email())) {
            throw new TenantAlreadyExistsException(request.email());
        }

        Tenant tenant = Tenant.builder()
                .companyName(request.companyName())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .status(TenantStatus.ACTIVE)
                .build();

        tenantRepository.save(tenant);
        log.info("Registered new tenant: {}", tenant.getEmail());

        TenantUserDetails userDetails = new TenantUserDetails(tenant);
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.of(
                token,
                jwtService.getExpirationSeconds(),
                tenant.getId(),
                tenant.getEmail(),
                tenant.getCompanyName()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.email(), request.password()));

            TenantUserDetails userDetails =
                    (TenantUserDetails) authentication.getPrincipal();

            String token = jwtService.generateToken(userDetails);

            // Reload for company name (not in UserDetails)
            Tenant tenant = tenantRepository.findByEmail(request.email())
                    .orElseThrow(InvalidCredentialsException::new);

            log.info("Tenant logged in: {}", userDetails.getUsername());

            return AuthResponse.of(
                    token,
                    jwtService.getExpirationSeconds(),
                    userDetails.getTenantId(),
                    userDetails.getUsername(),
                    tenant.getCompanyName()
            );

        } catch (BadCredentialsException | DisabledException ex) {
            throw new InvalidCredentialsException();
        }
    }

    @Transactional(readOnly = true)
    public TenantProfileResponse getProfile(TenantUserDetails userDetails) {
        Tenant tenant = tenantRepository.findById(userDetails.getTenantId())
                .orElseThrow(InvalidCredentialsException::new);

        return new TenantProfileResponse(
                tenant.getId(),
                tenant.getCompanyName(),
                tenant.getEmail(),
                tenant.getStatus(),
                tenant.getCreatedAt()
        );
    }
}