package com.studentportal.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "announcements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Announcement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String body;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "author_id", nullable = false) private User author;
    @Enumerated(EnumType.STRING) @Builder.Default private Priority priority = Priority.NORMAL;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "course_id") private Course course;
    @Column(name = "created_at") @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    public enum Priority { LOW, NORMAL, HIGH, URGENT }
}
