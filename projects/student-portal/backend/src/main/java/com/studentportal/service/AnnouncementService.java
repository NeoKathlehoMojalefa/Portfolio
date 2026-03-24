package com.studentportal.service;

import com.studentportal.model.*;
import com.studentportal.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service @RequiredArgsConstructor
public class AnnouncementService {
    private final AnnouncementRepository annRepo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;

    public List<Announcement> getAll() { return annRepo.findAllByOrderByCreatedAtDesc(); }

    public Announcement create(String title, String body, String priority, Long courseId, Long authorId) {
        User author = userRepo.findById(authorId).orElseThrow();
        Course course = courseId != null ? courseRepo.findById(courseId).orElse(null) : null;
        return annRepo.save(Announcement.builder().title(title).body(body).author(author).course(course)
                .priority(priority != null ? Announcement.Priority.valueOf(priority.toUpperCase()) : Announcement.Priority.NORMAL)
                .build());
    }

    public void delete(Long id) { annRepo.deleteById(id); }
}
