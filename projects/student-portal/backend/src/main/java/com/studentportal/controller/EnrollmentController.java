package com.studentportal.controller;

import com.studentportal.model.Enrollment;
import com.studentportal.repository.UserRepository;
import com.studentportal.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/enrollments") @RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollService;
    private final UserRepository userRepo;

    @GetMapping("/mine") public ResponseEntity<List<Enrollment>> getMine(@AuthenticationPrincipal UserDetails ud) { return ResponseEntity.ok(enrollService.getMine(uid(ud))); }
    @PostMapping public ResponseEntity<Enrollment> enroll(@AuthenticationPrincipal UserDetails ud, @RequestBody Map<String,Long> body) { return ResponseEntity.ok(enrollService.enroll(uid(ud), body.get("courseId"))); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> drop(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id) { enrollService.drop(uid(ud), id); return ResponseEntity.noContent().build(); }
    private Long uid(UserDetails ud) { return userRepo.findByEmail(ud.getUsername()).orElseThrow().getId(); }
}
