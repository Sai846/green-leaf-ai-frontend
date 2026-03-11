package com.SIMATS.greenleafai;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

import com.SIMATS.greenleafai.models.User;
import com.SIMATS.greenleafai.models.Plant;
import com.SIMATS.greenleafai.models.DiagnosisHistory;
import com.SIMATS.greenleafai.models.ApiResponse;

public interface ApiService {

        // --- Authentication ---
        @POST("/register")
        Call<AuthResponse> registerUser(@Body User user);

        @POST("/login")
        Call<AuthResponse> loginUser(@Body User user);

        // --- Diagnosis ---
        @Multipart
        @POST("/diagnose")
        Call<DiagnosisResponse> diagnosePlant(
                        @Part MultipartBody.Part image,
                        @Part("user_id") okhttp3.RequestBody userId);

        // --- History ---
        @GET("/history")
        Call<HistoryResponse> getDiagnosisHistory(@Query("user_id") int userId);

        @DELETE("/history/{id}")
        Call<ApiResponse<Void>> deleteHistory(@Path("id") int historyId);

        // --- Plants ---
        @GET("/plants")
        Call<PlantsResponse> getPlants(@Query("user_id") int userId);

        @Multipart
        @POST("/plants")
        Call<SinglePlantResponse> addPlant(
                        @Part("user_id") okhttp3.RequestBody userId,
                        @Part("name") okhttp3.RequestBody name,
                        @Part("location") okhttp3.RequestBody location,
                        @Part("created_at") okhttp3.RequestBody createdAt,
                        @Part("water_frequency_days") okhttp3.RequestBody waterFrequencyDays,
                        @Part MultipartBody.Part image // Optional
        );

        @Multipart
        @PUT("/plants/{id}")
        Call<SinglePlantResponse> updatePlant(
                        @Path("id") int plantId,
                        @Part("name") okhttp3.RequestBody name,
                        @Part("location") okhttp3.RequestBody location,
                        @Part("created_at") okhttp3.RequestBody createdAt,
                        @Part("water_frequency_days") okhttp3.RequestBody waterFrequencyDays,
                        @Part MultipartBody.Part image // Optional
        );

        @DELETE("/plants/{id}")
        Call<ApiResponse<Void>> deletePlant(@Path("id") int plantId);

        // --- User Profile ---
        @GET("/user/{id}")
        Call<UserResponse> getUserProfile(@Path("id") int userId);

        @PUT("/user/{id}")
        Call<UserResponse> updateUserProfile(@Path("id") int userId, @Body User user);

        @Multipart
        @PUT("/user/{id}")
        Call<UserResponse> updateUserProfileWithImage(
                        @Path("id") int userId,
                        @Part("username") okhttp3.RequestBody username,
                        @Part("email") okhttp3.RequestBody email,
                        @Part("phone_number") okhttp3.RequestBody phoneNumber,
                        @Part("location") okhttp3.RequestBody location,
                        @Part okhttp3.MultipartBody.Part profileImage);

        @PUT("/user/{id}/change-password")
        Call<ApiResponse<Void>> changePassword(@Path("id") int userId,
                        @Body com.SIMATS.greenleafai.models.ChangePasswordRequest request);
}
