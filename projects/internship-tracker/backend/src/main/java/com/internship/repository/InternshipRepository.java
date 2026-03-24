package com.internship.repository;
import com.internship.model.Internship;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface InternshipRepository extends JpaRepository<Internship,Long> {
    List<Internship> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Internship> findByIdAndUserId(Long id, Long userId);
    List<Internship> findByUserIdAndStatus(Long userId, Internship.Status status);
    List<Internship> findByUserIdAndCompanyContainingIgnoreCase(Long userId, String company);
}
