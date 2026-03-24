package com.studentportal.service;

import com.studentportal.model.*;
import com.studentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollRepo;
    private final CourseRepository courseRepo;
    private final UserRepository userRepo;

    public List<Enrollment> getMine(Long studentId) {
        return enrollRepo.findByStudentIdAndStatus(studentId, Enrollment.Status.ACTIVE);
    }

    @Transactional
    public Enrollment enroll(Long studentId, Long courseId) {
        Course course = courseRepo.findById(courseId).orElseThrow(() -> new RuntimeException("Course not found"));
        var existing = enrollRepo.findByStudentIdAndCourseId(studentId, courseId);
        if (existing.isPresent()) {
            Enrollment e = existing.get();
            if (e.getStatus() == Enrollment.Status.ACTIVE) throw new IllegalArgumentException("Already enrolled");
            e.setStatus(Enrollment.Status.ACTIVE); return enrollRepo.save(e);
        }
        User student = userRepo.findById(studentId).orElseThrow();
        return enrollRepo.save(Enrollment.builder().student(student).course(course).build());
    }

    @Transactional
    public void drop(Long studentId, Long enrollmentId) {
        Enrollment e = enrollRepo.findById(enrollmentId)
                .filter(en -> en.getStudent().getId().equals(studentId))
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));
        e.setStatus(Enrollment.Status.DROPPED); enrollRepo.save(e);
    }
}
