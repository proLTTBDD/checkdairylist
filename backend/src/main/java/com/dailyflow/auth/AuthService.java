package com.dailyflow.auth;

import com.dailyflow.category.Category;
import com.dailyflow.category.CategoryRepository;
import com.dailyflow.exception.ConflictException;
import com.dailyflow.exception.UnauthorizedException;
import com.dailyflow.security.JwtService;
import com.dailyflow.user.User;
import com.dailyflow.user.UserRepository;
import com.dailyflow.user.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class    AuthService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, CategoryRepository categoryRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        String username = req.username().trim();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email da duoc su dung");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username da duoc su dung");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password())); // luu BCrypt hash, khong luu mat khau that
        user.setFullName(req.fullName() != null ? req.fullName().trim() : null);
        user = userRepository.save(user);
        createDefaultCategories(user);
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Email hoac mat khau khong dung"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            // Cung thong bao voi truong hop sai email de khong lo email co ton tai hay khong
            throw new UnauthorizedException("Email hoac mat khau khong dung");
        }
        return Map.of(
                "token", jwtService.generateToken(user.getId(), user.getEmail()),
                "tokenType", "Bearer",
                "user", UserResponse.from(user));
    }

    private void createDefaultCategories(User user) {
        String[][] defaults = {{"Học tập", "#4CAF50"}, {"Công việc", "#2196F3"}, {"Cá nhân", "#FF9800"}};
        List<Category> list = new java.util.ArrayList<>();
        for (String[] d : defaults) {
            Category c = new Category();
            c.setUser(user);
            c.setName(d[0]);
            c.setColor(d[1]);
            list.add(c);
        }
        categoryRepository.saveAll(list);
    }
}
