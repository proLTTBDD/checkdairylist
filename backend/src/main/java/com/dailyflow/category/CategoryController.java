package com.dailyflow.category;

import com.dailyflow.exception.AccessDeniedException;
import com.dailyflow.exception.ResourceNotFoundException;
import com.dailyflow.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryController(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<CategoryResponse> list(@AuthenticationPrincipal Long userId) {
        return categoryRepository.findByUserIdOrderByIdAsc(userId).stream()
                .map(CategoryResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@AuthenticationPrincipal Long userId, @Valid @RequestBody CategoryRequest req) {
        Category c = new Category();
        c.setUser(userRepository.getReferenceById(userId));
        c.setName(req.name().trim());
        c.setColor(req.color() != null && !req.color().isBlank() ? req.color() : "#846EB2");
        return CategoryResponse.from(categoryRepository.save(c));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        // Chi xoa duoc danh muc cua chinh minh; task thuoc danh muc se duoc DB set category_id = NULL
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay danh muc"));
        if (!c.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Ban khong co quyen xoa danh muc nay");
        }
        categoryRepository.delete(c);
    }
}
