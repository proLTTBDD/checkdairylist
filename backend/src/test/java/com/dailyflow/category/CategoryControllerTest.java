package com.dailyflow.category;

import com.dailyflow.exception.AccessDeniedException;
import com.dailyflow.exception.ResourceNotFoundException;
import com.dailyflow.user.User;
import com.dailyflow.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CategoryController categoryController;

    private static User userWithId(Long id) throws Exception {
        User u = new User();
        Field f = User.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(u, id);
        return u;
    }

    private static Category categoryWithOwner(Long catId, Long ownerId, String name, String color) throws Exception {
        Category c = new Category();
        Field f = Category.class.getDeclaredField("id");
        f.setAccessible(true);
        f.set(c, catId);
        c.setUser(userWithId(ownerId));
        c.setName(name);
        c.setColor(color);
        return c;
    }

    @Test
    void listReturnsCategoriesForCurrentUser() throws Exception {
        Category c1 = categoryWithOwner(1L, 1L, "Học tập", "#4CAF50");
        Category c2 = categoryWithOwner(2L, 1L, "Công việc", "#2196F3");
        when(categoryRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(c1, c2));

        List<CategoryResponse> res = categoryController.list(1L);

        assertEquals(2, res.size());
        assertEquals("Học tập", res.get(0).name());
        assertEquals("#2196F3", res.get(1).color());
    }

    @Test
    void createTrimsNameAndAppliesDefaultColorWhenBlank() throws Exception {
        when(userRepository.getReferenceById(1L)).thenReturn(userWithId(1L));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryResponse res = categoryController.create(1L, new CategoryRequest("  Sức khỏe  ", "   "));

        assertEquals("Sức khỏe", res.name());
        assertEquals("#846EB2", res.color());
    }

    @Test
    void deleteRemovesCategoryOwnedByCurrentUser() throws Exception {
        Category owned = categoryWithOwner(5L, 1L, "Cá nhân", "#FF9800");
        when(categoryRepository.findById(5L)).thenReturn(Optional.of(owned));

        categoryController.delete(1L, 5L);

        verify(categoryRepository).delete(owned);
    }

    @Test
    void deleteThrowsAccessDeniedWhenCategoryBelongsToAnotherUser() throws Exception {
        Category other = categoryWithOwner(5L, 2L, "Riêng tư", "#F44336");
        when(categoryRepository.findById(5L)).thenReturn(Optional.of(other));

        assertThrows(AccessDeniedException.class, () -> categoryController.delete(1L, 5L));
    }

    @Test
    void deleteThrowsNotFoundWhenCategoryDoesNotExist() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryController.delete(1L, 99L));
    }
}
