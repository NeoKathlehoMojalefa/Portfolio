package com.studentportal.repository;
import com.studentportal.model.TimetableSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TimetableRepository extends JpaRepository<TimetableSlot,Long> {
    List<TimetableSlot> findByCourseIdIn(List<Long> courseIds);
}
