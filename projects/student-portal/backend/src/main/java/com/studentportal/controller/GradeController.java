package com.studentportal.controller;

import com.studentportal.repository.UserRepository;
import com.studentportal.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/grades") @RequiredArgsConstructor
class GradeController {
    private final GradeService gradeService;
    private final UserRepository userRepo;
    @GetMapping("/mine") public ResponseEntity<?> getMine(@AuthenticationPrincipal UserDetails ud) { return ResponseEntity.ok(gradeService.getMine(uid(ud))); }
    @PostMapping public ResponseEntity<?> create(@RequestBody Map<String,Object> b) {
        return ResponseEntity.ok(gradeService.create(
            toLong(b.get("studentId")), toLong(b.get("courseId")), (Integer)b.get("marks"),
            (String)b.get("type"), (String)b.get("semester"), (Integer)b.get("year"), (String)b.get("feedback")));
    }
    @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String,Object> b) { return ResponseEntity.ok(gradeService.update(id, (Integer)b.get("marks"), (String)b.get("feedback"))); }
    private Long uid(UserDetails ud) { return userRepo.findByEmail(ud.getUsername()).orElseThrow().getId(); }
    private Long toLong(Object o) { return o == null ? null : ((Number)o).longValue(); }
}

@RestController @RequestMapping("/api/timetable") @RequiredArgsConstructor
class TimetableController {
    private final TimetableService timetableService;
    private final UserRepository userRepo;
    @GetMapping("/mine") public ResponseEntity<?> getMine(@AuthenticationPrincipal UserDetails ud) { return ResponseEntity.ok(timetableService.getMine(uid(ud))); }
    @PostMapping public ResponseEntity<?> create(@RequestBody Map<String,Object> b) {
        return ResponseEntity.ok(timetableService.create(
            ((Number)b.get("courseId")).longValue(), (String)b.get("day"),
            (String)b.get("startTime"), (String)b.get("endTime"), (String)b.get("venue"), (String)b.get("type")));
    }
    private Long uid(UserDetails ud) { return userRepo.findByEmail(ud.getUsername()).orElseThrow().getId(); }
}

@RestController @RequestMapping("/api/announcements") @RequiredArgsConstructor
class AnnouncementController {
    private final AnnouncementService annService;
    private final UserRepository userRepo;
    @GetMapping public ResponseEntity<?> getAll() { return ResponseEntity.ok(annService.getAll()); }
    @PostMapping public ResponseEntity<?> create(@AuthenticationPrincipal UserDetails ud, @RequestBody Map<String,Object> b) {
        Long courseId = b.get("courseId") != null ? ((Number)b.get("courseId")).longValue() : null;
        return ResponseEntity.ok(annService.create((String)b.get("title"),(String)b.get("body"),(String)b.get("priority"),courseId,uid(ud)));
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { annService.delete(id); return ResponseEntity.noContent().build(); }
    private Long uid(UserDetails ud) { return userRepo.findByEmail(ud.getUsername()).orElseThrow().getId(); }
}
