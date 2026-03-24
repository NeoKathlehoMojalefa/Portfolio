package com.studentportal.repository;
import com.studentportal.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
    List<Enrollment> findByStudentIdAndStatus(Long studentId, Enrollment.Status status);
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
}
