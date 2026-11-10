package com.easyquiz.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.Repository.CategoryRepository;
import com.easyquiz.Repository.UserRepository;

import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public MainViewModel(@NonNull Application application) {
        super(application);
        this.categoryRepository = new CategoryRepository(application);
        this.userRepository = new UserRepository(application);
    }

    // Lấy danh sách danh mục (Offline cache + Server sync)
    public LiveData<List<CategoryModel>> loadCategories() {
        return categoryRepository.loadCategories();
    }

    // Lấy thông tin cá nhân (Coins, Streak)
    public LiveData<UserModel> loadProfile() {
        return userRepository.loadProfile();
    }

    // Lấy bảng xếp hạng vinh danh
    public LiveData<LeaderboardModel> loadLeaderboard() {
        return userRepository.loadLeaderboard();
    }

    public SessionManager getSessionManager() {
        return userRepository.getSessionManager();
    }
}
