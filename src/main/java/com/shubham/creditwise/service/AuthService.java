package com.shubham.creditwise.service;

import com.shubham.creditwise.dto.AuthDtos.AuthResponse;
import com.shubham.creditwise.dto.AuthDtos.LoginRequest;
import com.shubham.creditwise.dto.AuthDtos.RegisterRequest;
import com.shubham.creditwise.entity.AppUser;
import com.shubham.creditwise.entity.Role;
import com.shubham.creditwise.exception.EmailAlreadyUsedException;
import com.shubham.creditwise.repository.UserRepository;
import com.shubham.creditwise.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** New accounts are credit analysts; admins are created by configuration. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }
        AppUser user = users.save(new AppUser(request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), Role.ANALYST));
        return tokenFor(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        // Throws BadCredentialsException when the e-mail or password is wrong.
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        AppUser user = users.findByEmail(email).orElseThrow();
        return tokenFor(user);
    }

    private AuthResponse tokenFor(AppUser user) {
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, "Bearer", jwtService.expirationSeconds(), user.getRole().name());
    }
}
