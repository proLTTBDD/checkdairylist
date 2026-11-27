package com.dailyflow.auth;

import com.dailyflow.category.Category;
import com.dailyflow.category.CategoryRepository;
import com.dailyflow.exception.ConflictException;
import com.dailyflow.exception.UnauthorizedException;
import com.dailyflow.security.JwtService;
import com.dailyflow.user.User;
import com.dailyflow.user.UserRepository;
import com.dailyflow.user.UserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CategoryRepository categoryRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtService jwtService = new JwtService("dailyflow-test-secret-key-at-least-32-chars", 86400000L);

    @Test
    void registerHashesPasswordAndCreatesThreeVietnameseCategories() throws Exception {
        AuthService service = new AuthService(userRepository, categoryRepository, passwordEncoder, jwtService);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.existsByUsername("tester")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            Field f = User.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(u, 1L);
            return u;
        });

        RegisterRequest req = new RegisterRequest("  tester ", " TEST@Example.com ", "Secret@123", "  Nguyen Van A  ");
        UserResponse res = service.register(req);

        assertEquals("tester", res.username());
        assertEquals("test@example.com", res.email());
        assertEquals("Nguyen Van A", res.fullName());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertTrue(passwordEncoder.matches("Secret@123", userCaptor.getValue().getPassword()));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Category>> catCaptor = ArgumentCaptor.forClass(List.class);
        verify(categoryRepository).saveAll(catCaptor.capture());
        List<String> names = catCaptor.getValue().stream().map(Category::getName).toList();
        assertEquals(List.of("Học tập", "Công việc", "Cá nhân"), names);
    }

    @Test
    void registerThrowsConflictWhenEmailExists() {
        AuthService service = new AuthService(userRepository, categoryRepository, passwordEncoder, jwtService);
        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        assertThrows(ConflictException.class, () ->
                service.register(new RegisterRequest("user1", "dup@example.com", "Pass@123", "A")));
    }

    @Test
    void loginReturnsValidJwtToken() throws Exception {
        AuthService service = new AuthService(userRepository, categoryRepository, passwordEncoder, jwtService);
        User user = new User();
        Field f = User.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(user, 7L);
        user.setUsername("tester");
        user.setEmail("test@example.com");
        user.setPassword(passwordEncoder.encode("Pass@123"));

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        Map<String, Object> result = service.login(new LoginRequest("TEST@example.com", "Pass@123"));
        assertEquals("Bearer", result.get("tokenType"));
        String token = (String) result.get("token");
        assertEquals(Optional.of(7L), jwtService.parseUserId(token));
    }

    @Test
    void loginThrowsUnauthorizedOnWrongPassword() {
        AuthService service = new AuthService(userRepository, categoryRepository, passwordEncoder, jwtService);
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword(passwordEncoder.encode("Pass@123"));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        assertThrows(UnauthorizedException.class, () ->
                service.login(new LoginRequest("test@example.com", "wrong")));
    }
}
