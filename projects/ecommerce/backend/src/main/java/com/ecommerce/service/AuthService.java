package com.ecommerce.service;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;

    public Map<String,Object> register(String name, String email, String password) {
        if (userRepo.existsByEmail(email)) throw new IllegalArgumentException("Email already in use");
        User user = User.builder().name(name).email(email).password(encoder.encode(password)).build();
        userRepo.save(user);
        return buildResponse(user);
    }

    public Map<String,Object> login(String email, String password) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        User user = userRepo.findByEmail(email).orElseThrow();
        return buildResponse(user);
    }

    private Map<String,Object> buildResponse(User user) {
        UserDetails ud = new org.springframework.security.core.userdetails.User(
                user.getEmail(), user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        return Map.of("token", jwtUtil.generate(ud), "id", user.getId(),
                "name", user.getName(), "email", user.getEmail(), "role", user.getRole().name());
    }
}
