package com.dailyflow.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Ten danh muc khong duoc de trong")
        @Size(max = 100, message = "Ten toi da 100 ky tu")
        String name,
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Mau phai co dang #RRGGBB")
        String color) {
}
