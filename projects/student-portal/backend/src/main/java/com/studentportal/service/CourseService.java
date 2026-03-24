package com.studentportal.service;

import com.studentportal.model.Course;
import com.studentportal.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service @RequiredArgsConstructor
public class CourseService {
    private final CourseRepository repo;

    public List<Course> getAll(String dept, String semester, String search) {
        if (search != null && !search.isBlank()) return repo.findByNameContainingIgnoreCase(search);
        if (dept != null && !dept.isBlank())     return repo.findByDepartment(dept);
        if (semester != null && !semester.isBlank()) return repo.findBySemester(semester);
        return repo.findAll();
    }
    public Course getById(Long id) { return repo.findById(id).orElseThrow(() -> new RuntimeException("Course not found")); }
    public Course create(Course c) { return repo.save(c); }
    public Course update(Long id, Course data) {
        Course c = getById(id);
        if (data.getName() != null)        c.setName(data.getName());
        if (data.getDescription() != null) c.setDescription(data.getDescription());
        if (data.getCredits() != null)     c.setCredits(data.getCredits());
        if (data.getDepartment() != null)  c.setDepartment(data.getDepartment());
        if (data.getLecturer() != null)    c.setLecturer(data.getLecturer());
        return repo.save(c);
    }
    public void delete(Long id) { getById(id); repo.deleteById(id); }
}
