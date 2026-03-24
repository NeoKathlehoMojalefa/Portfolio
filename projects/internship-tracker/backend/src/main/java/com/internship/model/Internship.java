package com.internship.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity @Table(name = "internships")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Internship {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false) private User user;
    @Column(nullable = false) private String company;
    @Column(nullable = false) private String role;
    @Column(name = "date_applied", nullable = false) private LocalDate dateApplied;
    private LocalDate deadline;
    @Enumerated(EnumType.STRING) @Builder.Default private Status status = Status.APPLIED;
    @Builder.Default private String location = "";
    @Builder.Default private String salary = "";
    @Column(columnDefinition = "TEXT") @Builder.Default private String notes = "";
    @Column(name = "job_url") @Builder.Default private String jobUrl = "";
    @Column(name = "created_at") @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at") @Builder.Default private LocalDateTime updatedAt = LocalDateTime.now();
    @PreUpdate public void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public long daysUntilDeadline() {
        if (deadline == null) return Long.MAX_VALUE;
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    public enum Status { APPLIED, INTERVIEW, OFFER, REJECTED, WITHDRAWN }
}
