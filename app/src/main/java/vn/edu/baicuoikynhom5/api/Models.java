package vn.edu.baicuoikynhom5.api;

import java.util.List;

/** Cac lop du lieu khop voi JSON cua backend (docs/API.md). */
public class Models {

    public static class User {
        public Long id;
        public String username;
        public String email;
        public String fullName;
    }

    public static class LoginRequest {
        public String email;
        public String password;
        public LoginRequest(String email, String password) { this.email = email; this.password = password; }
    }

    public static class RegisterRequest {
        public String username;
        public String email;
        public String password;
        public String fullName;
        public RegisterRequest(String username, String email, String password, String fullName) {
            this.username = username; this.email = email; this.password = password; this.fullName = fullName;
        }
    }

    public static class LoginResponse {
        public String token;
        public String tokenType;
        public User user;
    }

    public static class RegisterResponse {
        public String message;
        public User user;
    }

    public static class Category {
        public Long id;
        public String name;
        public String color;
        @Override public String toString() { return name; }
    }

    public static class CategoryRequest {
        public String name;
        public String color;
        public CategoryRequest(String name, String color) { this.name = name; this.color = color; }
    }

    public static class Task {
        public Long id;
        public String title;
        public String description;
        public String taskDate;
        /** "HH:mm:ss" tu server, co the null. */
        public String taskTime;
        public String priority;
        public String status;
        public Long categoryId;
        public String categoryName;
    }

    /** Body tao/sua task. Khong co userId: backend tu lay tu JWT. */
    public static class TaskRequest {
        public String title;
        public String description;
        public String taskDate;
        /** "HH:mm" hoac null (khong dat gio). */
        public String taskTime;
        public String priority;
        public String status;
        public Long categoryId;
    }

    public static class StatusRequest {
        public String status;
        public StatusRequest(String status) { this.status = status; }
    }

    public static class Summary {
        public int total;
        public int todo;
        public int inProgress;
        public int done;
        public int completionRate;
    }

    public static class TaskList {
        public List<Task> items;
    }
}
