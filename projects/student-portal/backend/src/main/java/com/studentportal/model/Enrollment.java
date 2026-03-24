package com.studentportal.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "enrollments",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id","course_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Enrollment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "student_id", nullable = false) private User student;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "course_id", nullable = false) private Course course;
    @Enumerated(EnumType.STRING) @Builder.Default private Status status = Status.ACTIVE;
    @Column(name = "enrolled_at") @Builder.Default private LocalDateTime enrolledAt = LocalDateTime.now();
    public enum Status { ACTIVE, DROPPED, COMPLETED }
}
