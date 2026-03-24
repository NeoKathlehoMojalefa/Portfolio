package com.studentportal.service;

import com.studentportal.model.*;
import com.studentportal.repository.*;
import com.studentportal.security.JwtUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepo;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationManager authManager;
    @Mock JwtUtil jwtUtil;
    @InjectMocks AuthService authService;

    @Test
    @DisplayName("Register - success returns token and user details")
    void register_success() {
        when(userRepo.existsByEmail("test@portal.com")).thenReturn(false);
        when(userRepo.countByRole(User.Role.STUDENT)).thenReturn(0L);
        when(encoder.encode("pass123")).thenReturn("hashed");
        User saved = User.builder().id(1L).name("Alex").email("test@portal.com")
                .password("hashed").role(User.Role.STUDENT).studentNo("STU00001").programme("BSc IT").year(1).build();
        when(userRepo.save(any())).thenReturn(saved);
        when(jwtUtil.generate(any())).thenReturn("jwt-token");

        Map<String,Object> result = authService.register("Alex","test@portal.com","pass123","BSc IT",1);

        assertThat(result.get("token")).isEqualTo("jwt-token");
        assertThat(result.get("email")).isEqualTo("test@portal.com");
        assertThat(result.get("studentNo")).isEqualTo("STU00001");
    }

    @Test
    @DisplayName("Register - duplicate email throws exception")
    void register_duplicateEmail_throws() {
        when(userRepo.existsByEmail("taken@portal.com")).thenReturn(true);
        assertThatThrownBy(() -> authService.register("Bob","taken@portal.com","pass",null,null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already in use");
    }

    @Test
    @DisplayName("Login - valid credentials return token")
    void login_success() {
        User user = User.builder().id(1L).name("Alex").email("alex@portal.com")
                .password("hashed").role(User.Role.STUDENT).studentNo("STU00001").programme("BSc IT").year(1).build();
        when(userRepo.findByEmail("alex@portal.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generate(any())).thenReturn("jwt-token");

        Map<String,Object> result = authService.login("alex@portal.com","pass123");
        assertThat(result.get("token")).isEqualTo("jwt-token");
        assertThat(result.get("role")).isEqualTo("STUDENT");
    }
}

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock CourseRepository courseRepo;
    @InjectMocks CourseService courseService;

    @Test
    @DisplayName("getAll - no filters returns all courses")
    void getAll_noFilters() {
        List<Course> courses = List.of(
            Course.builder().id(1L).code("ITK201").name("Data Structures").credits(16).department("CS").build(),
            Course.builder().id(2L).code("ITK202").name("Databases").credits(16).department("CS").build()
        );
        when(courseRepo.findAll()).thenReturn(courses);
        List<Course> result = courseService.getAll(null, null, null);
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("getAll - search by name filters correctly")
    void getAll_withSearch() {
        List<Course> courses = List.of(Course.builder().id(1L).name("Data Structures").build());
        when(courseRepo.findByNameContainingIgnoreCase("data")).thenReturn(courses);
        List<Course> result = courseService.getAll(null, null, "data");
        assertThat(result).hasSize(1).first().extracting(Course::getName).isEqualTo("Data Structures");
    }

    @Test
    @DisplayName("getById - missing id throws exception")
    void getById_notFound() {
        when(courseRepo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> courseService.getById(99L))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("Course not found");
    }

    @Test
    @DisplayName("delete - removes course")
    void delete_success() {
        Course c = Course.builder().id(1L).name("Web Dev").build();
        when(courseRepo.findById(1L)).thenReturn(Optional.of(c));
        courseService.delete(1L);
        verify(courseRepo).deleteById(1L);
    }
}

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock EnrollmentRepository enrollRepo;
    @Mock CourseRepository courseRepo;
    @Mock UserRepository userRepo;
    @InjectMocks EnrollmentService enrollService;

    @Test
    @DisplayName("enroll - new enrollment saves successfully")
    void enroll_new() {
        Course c = Course.builder().id(1L).name("Web Dev").build();
        User u   = User.builder().id(1L).email("s@portal.com").build();
        when(courseRepo.findById(1L)).thenReturn(Optional.of(c));
        when(enrollRepo.findByStudentIdAndCourseId(1L,1L)).thenReturn(Optional.empty());
        when(userRepo.findById(1L)).thenReturn(Optional.of(u));
        Enrollment saved = Enrollment.builder().id(1L).student(u).course(c).status(Enrollment.Status.ACTIVE).build();
        when(enrollRepo.save(any())).thenReturn(saved);

        Enrollment result = enrollService.enroll(1L, 1L);
        assertThat(result.getStatus()).isEqualTo(Enrollment.Status.ACTIVE);
        assertThat(result.getCourse().getName()).isEqualTo("Web Dev");
    }

    @Test
    @DisplayName("enroll - already active throws exception")
    void enroll_duplicate_throws() {
        Course c = Course.builder().id(1L).build();
        when(courseRepo.findById(1L)).thenReturn(Optional.of(c));
        Enrollment existing = Enrollment.builder().status(Enrollment.Status.ACTIVE).build();
        when(enrollRepo.findByStudentIdAndCourseId(1L,1L)).thenReturn(Optional.of(existing));
        assertThatThrownBy(() -> enrollService.enroll(1L,1L))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Already enrolled");
    }
}
