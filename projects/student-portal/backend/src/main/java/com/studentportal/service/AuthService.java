package com.studentportal.service;

import com.studentportal.model.User;
import com.studentportal.repository.UserRepository;
import com.studentportal.security.JwtUtil;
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

    public Map<String,Object> register(String name, String email, String password, String programme, Integer year) {
        if (userRepo.existsByEmail(email)) throw new IllegalArgumentException("Email already in use");
        long count = userRepo.countByRole(User.Role.STUDENT);
        String no  = String.format("STU%05d", count + 1);
        User user  = User.builder().name(name).email(email).password(encoder.encode(password))
                .role(User.Role.STUDENT).studentNo(no)
                .programme(programme != null ? programme : "")
                .year(year != null ? year : 1).build();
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
                "name", user.getName(), "email", user.getEmail(),
                "role", user.getRole().name(),
                "studentNo", user.getStudentNo() != null ? user.getStudentNo() : "",
                "programme", user.getProgramme(), "year", user.getYear());
    }
}
