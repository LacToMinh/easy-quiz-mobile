package com.easyquiz.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Domain.QuizAttemptModel;
import com.easyquiz.Network.Dto.AttemptDto;
import com.easyquiz.Repository.QuizRepository;

import java.util.List;

public class QuizViewModel extends AndroidViewModel {
    private final QuizRepository quizRepository;

    public QuizViewModel(@NonNull Application application) {
        super(application);
        this.quizRepository = new QuizRepository(application);
    }

    // Tải danh sách câu hỏi theo danh mục
    public LiveData<List<QuestionModel>> loadQuestions(int categoryId) {
        return quizRepository.loadQuestions(categoryId);
    }

    // Nộp bài thi
    public LiveData<AttemptDto.SubmitResponse> submitQuiz(AttemptDto.SubmitRequest request) {
        return quizRepository.submitQuiz(request);
    }

    // Xem lại chi tiết bài thi
    public LiveData<QuizAttemptModel> loadAttemptDetail(int attemptId) {
        return quizRepository.loadAttemptDetail(attemptId);
    }

    // Lịch sử bài thi
    public LiveData<List<QuizAttemptModel>> loadAttemptHistory() {
        return quizRepository.loadAttemptHistory();
    }

    // Đánh dấu bookmark câu hỏi
    public void toggleBookmark(int questionId, boolean newStatus) {
        quizRepository.toggleBookmark(questionId, newStatus);
    }
}
