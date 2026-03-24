package com.studentportal.service;

import com.studentportal.model.*;
import com.studentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class TimetableService {
    private final TimetableRepository timetableRepo;
    private final EnrollmentRepository enrollRepo;
    private final CourseRepository courseRepo;
    private static final List<String> DAY_ORDER = List.of("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY");

    public Map<String,Object> getMine(Long studentId) {
        List<Long> courseIds = enrollRepo.findByStudentIdAndStatus(studentId, Enrollment.Status.ACTIVE)
                .stream().map(e -> e.getCourse().getId()).collect(Collectors.toList());
        List<TimetableSlot> slots = timetableRepo.findByCourseIdIn(courseIds);
        slots.sort(Comparator.comparingInt(s -> DAY_ORDER.indexOf(s.getDay().name())));
        Map<String,List<TimetableSlot>> grouped = new LinkedHashMap<>();
        DAY_ORDER.forEach(d -> grouped.put(d, slots.stream()
                .filter(s -> s.getDay().name().equals(d)).collect(Collectors.toList())));
        return Map.of("slots", slots, "grouped", grouped);
    }

    public TimetableSlot create(Long courseId, String day, String start, String end, String venue, String type) {
        Course c = courseRepo.findById(courseId).orElseThrow();
        return timetableRepo.save(TimetableSlot.builder().course(c)
                .day(TimetableSlot.Day.valueOf(day.toUpperCase()))
                .startTime(start).endTime(end)
                .venue(venue != null ? venue : "")
                .type(type != null ? TimetableSlot.SlotType.valueOf(type.toUpperCase()) : TimetableSlot.SlotType.LECTURE)
                .build());
    }
}
