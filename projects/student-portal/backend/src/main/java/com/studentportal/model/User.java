package com.studentportal.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    @Enumerated(EnumType.STRING) @Builder.Default private Role role = Role.STUDENT;
    @Column(name = "student_no", unique = true) private String studentNo;
    @Builder.Default private String programme = "";
    @Builder.Default private Integer year = 1;
    @Column(name = "created_at") @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    public enum Role { STUDENT, ADMIN }
}
