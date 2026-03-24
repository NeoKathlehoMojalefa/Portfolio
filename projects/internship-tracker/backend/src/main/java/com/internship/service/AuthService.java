package com.internship.service;

import com.internship.model.User;
import com.internship.repository.UserRepository;
import com.internship.security.JwtUtil;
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
        return buildResponse(userRepo.findByEmail(email).orElseThrow());
    }
    private Map<String,Object> buildResponse(User u) {
        UserDetails ud = new org.springframework.security.core.userdetails.User(u.getEmail(), u.getPassword(), List.of(new SimpleGrantedAuthority("ROLE_USER")));
        return Map.of("token", jwtUtil.generate(ud), "id", u.getId(), "name", u.getName(), "email", u.getEmail());
    }
}
