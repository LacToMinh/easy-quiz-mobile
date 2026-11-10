package com.easyquiz.Network;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Network.Dto.AttemptDto;
import com.easyquiz.Network.Dto.AuthDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    // Auth
    @POST("auth/login")
    Call<AuthDto.AuthResponse> login(@Body AuthDto.LoginRequest request);

    @POST("auth/register")
    Call<AuthDto.AuthResponse> register(@Body AuthDto.RegisterRequest request);

    @GET("auth/profile")
    Call<UserModel> getProfile();

    // Categories
    @GET("categories")
    Call<List<CategoryModel>> getCategories();

    @GET("categories/{id}")
    Call<CategoryModel> getCategoryDetail(@Path("id") int id);

    // Questions
    @GET("questions")
    Call<List<QuestionModel>> getQuestionsByCategory(@Query("categoryId") int categoryId);

    @POST("questions/{id}/bookmark")
    Call<Void> toggleBookmark(@Path("id") int id);

    @GET("questions/bookmarks")
    Call<List<QuestionModel>> getBookmarkedQuestions();

    // Attempts
    @POST("attempts/submit")
    Call<AttemptDto.SubmitResponse> submitAttempt(@Body AttemptDto.SubmitRequest request);

    @GET("attempts/history")
    Call<List<QuizAttemptModel>> getAttemptHistory();

    @GET("attempts/{id}")
    Call<QuizAttemptModel> getAttemptDetail(@Path("id") int id);

    // Leaderboard
    @GET("leaderboard")
    Call<LeaderboardModel> getLeaderboard();

    // AI Quiz Generator
    @POST("ai/generate-quiz")
    Call<com.easyquiz.Network.Dto.AiQuizDto.GenerateResponse> generateAiQuiz(@Body com.easyquiz.Network.Dto.AiQuizDto.GenerateRequest request);
}

