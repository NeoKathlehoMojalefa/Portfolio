package com.studentportal.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "grades")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Grade {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "student_id", nullable = false) private User student;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "course_id", nullable = false) private Course course;
    @Column(nullable = false) private Integer marks;
    private String grade;
    @Enumerated(EnumType.STRING) @Builder.Default private Type type = Type.EXAM;
    @Builder.Default private String semester = "Semester 1";
    @Builder.Default private Integer year = 2025;
    @Column(columnDefinition = "TEXT") @Builder.Default private String feedback = "";
    @Column(name = "created_at") @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    public enum Type { EXAM, TEST, ASSIGNMENT, PROJECT }

    @PrePersist @PreUpdate
    public void computeGrade() {
        if      (marks >= 75) grade = "A";
        else if (marks >= 65) grade = "B";
        else if (marks >= 55) grade = "C";
        else if (marks >= 45) grade = "D";
        else                  grade = "F";
    }
}
