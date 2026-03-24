package com.internship.service;

import com.internship.model.Internship;
import com.internship.model.User;
import com.internship.repository.InternshipRepository;
import com.internship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class InternshipService {
    private final InternshipRepository repo;
    private final UserRepository userRepo;

    public List<Map<String,Object>> getAll(Long userId, String status, String search) {
        List<Internship> list;
        if (status != null && !status.isBlank())
            list = repo.findByUserIdAndStatus(userId, Internship.Status.valueOf(status.toUpperCase()));
        else if (search != null && !search.isBlank())
            list = repo.findByUserIdAndCompanyContainingIgnoreCase(userId, search);
        else
            list = repo.findByUserIdOrderByCreatedAtDesc(userId);
        return list.stream().map(this::toMap).collect(Collectors.toList());
    }

    public Map<String,Object> getById(Long userId, Long id) {
        return toMap(repo.findByIdAndUserId(id, userId).orElseThrow(() -> new RuntimeException("Not found")));
    }

    public Map<String,Object> create(Long userId, Map<String,Object> body) {
        User user = userRepo.findById(userId).orElseThrow();
        Internship i = Internship.builder()
                .user(user)
                .company((String) body.get("company"))
                .role((String) body.get("role"))
                .dateApplied(LocalDate.parse((String) body.get("dateApplied")))
                .deadline(body.get("deadline") != null ? LocalDate.parse((String)body.get("deadline")) : null)
                .status(Internship.Status.APPLIED)
                .location(body.get("location") != null ? (String)body.get("location") : "")
                .salary(body.get("salary") != null ? (String)body.get("salary") : "")
                .notes(body.get("notes") != null ? (String)body.get("notes") : "")
                .jobUrl(body.get("jobUrl") != null ? (String)body.get("jobUrl") : "")
                .build();
        return toMap(repo.save(i));
    }

    public Map<String,Object> update(Long userId, Long id, Map<String,Object> body) {
        Internship i = repo.findByIdAndUserId(id, userId).orElseThrow();
        if (body.get("status")   != null) i.setStatus(Internship.Status.valueOf(((String)body.get("status")).toUpperCase()));
        if (body.get("notes")    != null) i.setNotes((String) body.get("notes"));
        if (body.get("deadline") != null) i.setDeadline(LocalDate.parse((String) body.get("deadline")));
        if (body.get("location") != null) i.setLocation((String) body.get("location"));
        if (body.get("salary")   != null) i.setSalary((String) body.get("salary"));
        if (body.get("jobUrl")   != null) i.setJobUrl((String) body.get("jobUrl"));
        return toMap(repo.save(i));
    }

    public void delete(Long userId, Long id) {
        Internship i = repo.findByIdAndUserId(id, userId).orElseThrow();
        repo.delete(i);
    }

    public Map<String,Object> getStats(Long userId) {
        List<Internship> all = repo.findByUserIdOrderByCreatedAtDesc(userId);
        Map<String,Long> counts = new LinkedHashMap<>();
        for (Internship.Status s : Internship.Status.values())
            counts.put(s.name(), all.stream().filter(i -> i.getStatus() == s).count());
        long urgent = all.stream().filter(i -> { long d = i.daysUntilDeadline(); return d >= 0 && d <= 7; }).count();
        return Map.of("total", (long)all.size(), "counts", counts, "urgent", urgent);
    }

    private Map<String,Object> toMap(Internship i) {
        long days = i.daysUntilDeadline();
        String deadlineLabel = days == Long.MAX_VALUE ? "No deadline"
                : days < 0 ? Math.abs(days) + "d ago"
                : days == 0 ? "Today!"
                : days + "d left";
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id", i.getId()); m.put("company", i.getCompany()); m.put("role", i.getRole());
        m.put("dateApplied", i.getDateApplied().toString());
        m.put("deadline", i.getDeadline() != null ? i.getDeadline().toString() : null);
        m.put("deadlineLabel", deadlineLabel); m.put("daysUntilDeadline", days);
        m.put("status", i.getStatus().name()); m.put("location", i.getLocation());
        m.put("salary", i.getSalary()); m.put("notes", i.getNotes());
        m.put("jobUrl", i.getJobUrl()); m.put("createdAt", i.getCreatedAt().toString());
        return m;
    }
}
