package vn.edu.baicuoikynhom5.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @POST("auth/register")
    Call<Models.RegisterResponse> register(@Body Models.RegisterRequest body);

    @POST("auth/login")
    Call<Models.LoginResponse> login(@Body Models.LoginRequest body);

    @GET("tasks")
    Call<List<Models.Task>> getTasks(@Query("date") String date,
                                     @Query("status") String status,
                                     @Query("priority") String priority);

    @GET("tasks/{id}")
    Call<Models.Task> getTask(@Path("id") long id);

    @POST("tasks")
    Call<Models.Task> createTask(@Body Models.TaskRequest body);

    @PUT("tasks/{id}")
    Call<Models.Task> updateTask(@Path("id") long id, @Body Models.TaskRequest body);

    @PATCH("tasks/{id}/status")
    Call<Models.Task> updateStatus(@Path("id") long id, @Body Models.StatusRequest body);

    @DELETE("tasks/{id}")
    Call<Void> deleteTask(@Path("id") long id);

    @GET("categories")
    Call<List<Models.Category>> getCategories();

    @POST("categories")
    Call<Models.Category> createCategory(@Body Models.CategoryRequest body);

    @DELETE("categories/{id}")
    Call<Void> deleteCategory(@Path("id") long id);

    @GET("dashboard/summary")
    Call<Models.Summary> getSummary(@Query("date") String date);
}
