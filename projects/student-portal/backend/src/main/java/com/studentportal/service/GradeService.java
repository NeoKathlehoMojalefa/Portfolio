package com.studentportal.service;

import com.studentportal.model.*;
import com.studentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service @RequiredArgsConstructor
public class GradeService {
    private final GradeRepository gradeRepo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;

    public Map<String,Object> getMine(Long studentId) {
        List<Grade> grades = gradeRepo.findByStudentId(studentId);
        Map<String,Double> pts = Map.of("A",4.0,"B",3.0,"C",2.0,"D",1.0,"F",0.0);
        double gpa = grades.stream().filter(g -> g.getType() == Grade.Type.EXAM)
                .mapToDouble(g -> pts.getOrDefault(g.getGrade(), 0.0))
                .average().orElse(0);
        gpa = Math.round(gpa * 100.0) / 100.0;
        return Map.of("grades", grades, "gpa", gpa);
    }

    public Grade create(Long studentId, Long courseId, Integer marks, String type, String semester, Integer year, String feedback) {
        User student = userRepo.findById(studentId).orElseThrow();
        Course course = courseRepo.findById(courseId).orElseThrow();
        Grade g = Grade.builder().student(student).course(course).marks(marks)
                .type(type != null ? Grade.Type.valueOf(type.toUpperCase()) : Grade.Type.EXAM)
                .semester(semester != null ? semester : "Semester 1")
                .year(year != null ? year : 2025)
                .feedback(feedback != null ? feedback : "").build();
        g.computeGrade(); return gradeRepo.save(g);
    }

    public Grade update(Long id, Integer marks, String feedback) {
        Grade g = gradeRepo.findById(id).orElseThrow();
        if (marks != null) { g.setMarks(marks); g.computeGrade(); }
        if (feedback != null) g.setFeedback(feedback);
        return gradeRepo.save(g);
    }
}
