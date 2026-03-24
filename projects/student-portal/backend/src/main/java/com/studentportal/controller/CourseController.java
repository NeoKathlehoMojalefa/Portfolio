package com.studentportal.controller;

import com.studentportal.model.Course;
import com.studentportal.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/courses") @RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<List<Course>> getAll(
            @RequestParam(required=false) String department,
            @RequestParam(required=false) String semester,
            @RequestParam(required=false) String search) {
        return ResponseEntity.ok(courseService.getAll(department, semester, search));
    }
    @GetMapping("/{id}") public ResponseEntity<Course> getOne(@PathVariable Long id) { return ResponseEntity.ok(courseService.getById(id)); }
    @PostMapping
    public ResponseEntity<Course> create(@RequestBody Map<String,Object> body) {
        Course c = Course.builder()
                .code(((String)body.get("code")).toUpperCase())
                .name((String) body.get("name"))
                .description((String) body.get("description"))
                .credits((Integer) body.get("credits"))
                .department((String) body.get("department"))
                .lecturer(body.get("lecturer") != null ? (String)body.get("lecturer") : "")
                .semester(body.get("semester") != null ? (String)body.get("semester") : "Semester 1")
                .year(body.get("year") != null ? (Integer)body.get("year") : 1)
                .build();
        return ResponseEntity.ok(courseService.create(c));
    }
    @PutMapping("/{id}")  public ResponseEntity<Course> update(@PathVariable Long id, @RequestBody Course body) { return ResponseEntity.ok(courseService.update(id, body)); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { courseService.delete(id); return ResponseEntity.noContent().build(); }
}
