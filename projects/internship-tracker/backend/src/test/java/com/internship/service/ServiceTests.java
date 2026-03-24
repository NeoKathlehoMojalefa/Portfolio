package com.internship.service;

import com.internship.model.*;
import com.internship.repository.*;
import com.internship.security.JwtUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternshipAuthServiceTest {

    @Mock UserRepository userRepo;
    @Mock PasswordEncoder encoder;
    @Mock AuthenticationManager authManager;
    @Mock JwtUtil jwtUtil;
    @InjectMocks AuthService authService;

    @Test @DisplayName("Register - success")
    void register_success() {
        when(userRepo.existsByEmail(any())).thenReturn(false);
        when(encoder.encode("pass")).thenReturn("hashed");
        User saved = User.builder().id(1L).name("Alex").email("alex@email.com").password("hashed").build();
        when(userRepo.save(any())).thenReturn(saved);
        when(jwtUtil.generate(any())).thenReturn("token");
        Map<String,Object> r = authService.register("Alex","alex@email.com","pass");
        assertThat(r.get("token")).isEqualTo("token");
        assertThat(r.get("name")).isEqualTo("Alex");
    }
}

@ExtendWith(MockitoExtension.class)
class InternshipServiceTest {

    @Mock InternshipRepository repo;
    @Mock UserRepository userRepo;
    @InjectMocks InternshipService service;

    private User user;

    @BeforeEach
    void setup() { user = User.builder().id(1L).name("Alex").email("alex@email.com").build(); }

    @Test @DisplayName("getAll - returns user internships ordered by date")
    void getAll_returnsList() {
        List<Internship> list = List.of(
            Internship.builder().id(1L).user(user).company("Stripe").role("Backend Intern")
                .dateApplied(LocalDate.now()).status(Internship.Status.APPLIED).build(),
            Internship.builder().id(2L).user(user).company("Figma").role("Design Intern")
                .dateApplied(LocalDate.now()).status(Internship.Status.INTERVIEW).build()
        );
        when(repo.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(list);
        List<Map<String,Object>> result = service.getAll(1L, null, null);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).get("company")).isEqualTo("Stripe");
    }

    @Test @DisplayName("getAll - status filter returns matching")
    void getAll_filterByStatus() {
        Internship i = Internship.builder().id(1L).user(user).company("Stripe").role("Intern")
                .dateApplied(LocalDate.now()).status(Internship.Status.INTERVIEW).build();
        when(repo.findByUserIdAndStatus(1L, Internship.Status.INTERVIEW)).thenReturn(List.of(i));
        List<Map<String,Object>> result = service.getAll(1L, "INTERVIEW", null);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).get("status")).isEqualTo("INTERVIEW");
    }

    @Test @DisplayName("create - new application saved and returned")
    void create_success() {
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        Internship saved = Internship.builder().id(1L).user(user).company("Vercel").role("Frontend Intern")
                .dateApplied(LocalDate.now()).status(Internship.Status.APPLIED).location("Remote")
                .notes("").salary("").jobUrl("").build();
        when(repo.save(any())).thenReturn(saved);
        Map<String,Object> body = Map.of("company","Vercel","role","Frontend Intern",
                "dateApplied", LocalDate.now().toString(), "location","Remote");
        Map<String,Object> result = service.create(1L, body);
        assertThat(result.get("company")).isEqualTo("Vercel");
        assertThat(result.get("status")).isEqualTo("APPLIED");
    }

    @Test @DisplayName("getById - not found throws exception")
    void getById_notFound() {
        when(repo.findByIdAndUserId(99L,1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(1L, 99L))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("Not found");
    }

    @Test @DisplayName("getStats - counts statuses correctly")
    void getStats_correctCounts() {
        List<Internship> all = List.of(
            Internship.builder().id(1L).user(user).company("A").role("R").dateApplied(LocalDate.now()).status(Internship.Status.APPLIED).build(),
            Internship.builder().id(2L).user(user).company("B").role("R").dateApplied(LocalDate.now()).status(Internship.Status.APPLIED).build(),
            Internship.builder().id(3L).user(user).company("C").role("R").dateApplied(LocalDate.now()).status(Internship.Status.INTERVIEW).build()
        );
        when(repo.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(all);
        Map<String,Object> stats = service.getStats(1L);
        assertThat(stats.get("total")).isEqualTo(3L);
        Map<?,?> counts = (Map<?,?>)stats.get("counts");
        assertThat(counts.get("APPLIED")).isEqualTo(2L);
        assertThat(counts.get("INTERVIEW")).isEqualTo(1L);
    }
}
