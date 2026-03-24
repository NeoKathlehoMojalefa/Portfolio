package com.studentportal.repository;
import com.studentportal.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CourseRepository extends JpaRepository<Course,Long> {
    List<Course> findByDepartment(String department);
    List<Course> findBySemester(String semester);
    List<Course> findByNameContainingIgnoreCase(String name);
}
