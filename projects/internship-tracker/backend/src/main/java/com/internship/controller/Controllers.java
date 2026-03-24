package com.internship.controller;

import com.internship.repository.UserRepository;
import com.internship.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
class AuthController {
    private final AuthService authService;
    @PostMapping("/register") public ResponseEntity<?> register(@RequestBody Map<String,String> b) { return ResponseEntity.ok(authService.register(b.get("name"), b.get("email"), b.get("password"))); }
    @PostMapping("/login")    public ResponseEntity<?> login(@RequestBody Map<String,String> b)    { return ResponseEntity.ok(authService.login(b.get("email"), b.get("password"))); }
}

@RestController @RequestMapping("/api/internships") @RequiredArgsConstructor
class InternshipController {
    private final InternshipService service;
    private final UserRepository userRepo;

    @GetMapping        public ResponseEntity<?> getAll(@AuthenticationPrincipal UserDetails ud, @RequestParam(required=false) String status, @RequestParam(required=false) String search) { return ResponseEntity.ok(service.getAll(uid(ud), status, search)); }
    @GetMapping("/stats") public ResponseEntity<?> stats(@AuthenticationPrincipal UserDetails ud) { return ResponseEntity.ok(service.getStats(uid(ud))); }
    @GetMapping("/{id}") public ResponseEntity<?> getOne(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id) { return ResponseEntity.ok(service.getById(uid(ud), id)); }
    @PostMapping       public ResponseEntity<?> create(@AuthenticationPrincipal UserDetails ud, @RequestBody Map<String,Object> body) { return ResponseEntity.status(201).body(service.create(uid(ud), body)); }
    @PutMapping("/{id}") public ResponseEntity<?> update(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id, @RequestBody Map<String,Object> body) { return ResponseEntity.ok(service.update(uid(ud), id, body)); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id) { service.delete(uid(ud), id); return ResponseEntity.noContent().build(); }
    private Long uid(UserDetails ud) { return userRepo.findByEmail(ud.getUsername()).orElseThrow().getId(); }
}
