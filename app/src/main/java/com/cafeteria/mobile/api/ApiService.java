package com.cafeteria.mobile.api;

import com.cafeteria.mobile.model.MenuItem;
import java.util.List;
import java.util.Map;
import com.cafeteria.mobile.model.User;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {
    @GET("api/menu")
    Call<List<MenuItem>> getWeeklyMenu(@Query("scope") String scope);

    // FIXED: Server expects "id", not "studentId"
    @POST("api/login")
    @FormUrlEncoded
    Call<User> login(@Field("id") String studentId, @Field("password") String password);

    // Announcements/Messages endpoint
    @GET("MessageServlet")
    Call<List<Map<String, String>>> getMessages(@Query("format") String format);

    @GET("api/meal-history")
    Call<List<Map<String, String>>> getMealHistory(@Query("id") String studentId);

    @GET("api/student-info")
    Call<Map<String, Object>> getStudentInfo(@Query("id") String studentId);

    @FormUrlEncoded
    @POST("FeedbackServlet")
    Call<ResponseBody> submitFeedback(
        @Field("id") String studentId,
        @Field("mealType") String mealType,
        @Field("rating") int rating,
        @Field("comment") String comment
    );

    // Profile Updates
    @Multipart
    @POST("StudentProfileServlet")
    Call<ResponseBody> updateProfilePhoto(
        @Part("action") RequestBody action,
        @Part("id") RequestBody id,
        @Part MultipartBody.Part photo
    );

    @FormUrlEncoded
    @POST("StudentProfileServlet")
    Call<ResponseBody> updatePassword(
        @Field("action") String action,
        @Field("id") String id,
        @Field("oldPassword") String oldPassword,
        @Field("newPassword") String newPassword,
        @Field("confirmPassword") String confirmPassword
    );
}
