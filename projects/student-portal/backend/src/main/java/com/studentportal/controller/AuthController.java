package com.studentportal.controller;

import com.studentportal.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String,Object> body) {
        return ResponseEntity.ok(authService.register(
            (String) body.get("name"), (String) body.get("email"), (String) body.get("password"),
            (String) body.get("programme"), body.get("year") != null ? (Integer) body.get("year") : 1));
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> body) {
        return ResponseEntity.ok(authService.login(body.get("email"), body.get("password")));
    }
}
