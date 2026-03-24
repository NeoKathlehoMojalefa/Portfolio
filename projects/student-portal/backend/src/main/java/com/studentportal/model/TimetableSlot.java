package com.studentportal.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "timetable")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TimetableSlot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "course_id", nullable = false) private Course course;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Day day;
    @Column(name = "start_time", nullable = false) private String startTime;
    @Column(name = "end_time",   nullable = false) private String endTime;
    @Builder.Default private String venue = "";
    @Enumerated(EnumType.STRING) @Builder.Default private SlotType type = SlotType.LECTURE;
    public enum Day  { MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY }
    public enum SlotType { LECTURE, TUTORIAL, PRACTICAL, LAB }
}
