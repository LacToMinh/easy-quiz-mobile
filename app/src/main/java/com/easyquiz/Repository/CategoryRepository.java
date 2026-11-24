package com.easyquiz.Repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.easyquiz.Database.AppDatabase;
import com.easyquiz.Database.Dao.CategoryDao;
import com.easyquiz.Database.Entity.CategoryEntity;
import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Network.ApiClient;
import com.easyquiz.Network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryRepository {
    private static final String TAG = "CategoryRepository";
    private final CategoryDao categoryDao;
    private final ApiService apiService;
    private final com.easyquiz.Helper.SessionManager sessionManager;

    public CategoryRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.categoryDao = db.categoryDao();
        this.apiService = ApiClient.getApiService(context);
        this.sessionManager = new com.easyquiz.Helper.SessionManager(context);
    }

    /**
     * Cơ chế Offline-First:
     * 1. Đọc ngay từ Room Database để hiển thị tức thì không cần chờ mạng.
     * 2. Gọi Retrofit lên NestJS backend lấy danh sách mới nhất.
     * 3. Lưu vào Room Database và cập nhật LiveData.
     */
    public LiveData<List<CategoryModel>> loadCategories() {
        MutableLiveData<List<CategoryModel>> liveData = new MutableLiveData<>();

        // Bước 1: Đọc từ Room Cache trên máy (chỉ lấy đề hệ thống + đề của tài khoản hiện tại)
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int currentUserId = sessionManager.getCurrentUserId();
            List<CategoryEntity> cachedEntities = categoryDao.getCategoriesForUser(currentUserId);
            if (cachedEntities != null && !cachedEntities.isEmpty()) {
                List<CategoryModel> cachedList = new ArrayList<>();
                for (CategoryEntity entity : cachedEntities) {
                    cachedList.add(entity.toModel());
                }
                liveData.postValue(cachedList);
            } else {
                List<CategoryModel> defaults = getDefaultCategories();
                List<CategoryEntity> entities = new ArrayList<>();
                for (CategoryModel model : defaults) {
                    entities.add(CategoryEntity.fromModel(model));
                }
                categoryDao.insertAll(entities);
                liveData.postValue(defaults);
            }
        });

        // Bước 2: Gọi API đồng bộ ngầm
        apiService.getCategories().enqueue(new Callback<List<CategoryModel>>() {
            @Override
            public void onResponse(@NonNull Call<List<CategoryModel>> call, @NonNull Response<List<CategoryModel>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    List<CategoryModel> freshList = response.body();
                    liveData.setValue(freshList);

                    // Bước 3: Cập nhật lại Room Cache nhưng giữ lại các bộ đề người dùng đã tự tạo
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        List<CategoryEntity> entities = new ArrayList<>();
                        for (CategoryModel model : freshList) {
                            entities.add(CategoryEntity.fromModel(model));
                        }
                        categoryDao.insertAll(entities);

                        // Trả về danh sách đầy đủ từ Room (đề hệ thống + đề tự tạo của tài khoản hiện tại)
                        List<CategoryEntity> allFromDb = categoryDao.getCategoriesForUser(sessionManager.getCurrentUserId());
                        if (allFromDb != null && !allFromDb.isEmpty()) {
                            List<CategoryModel> combinedList = new ArrayList<>();
                            for (CategoryEntity entity : allFromDb) {
                                combinedList.add(entity.toModel());
                            }
                            liveData.postValue(combinedList);
                        }
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<CategoryModel>> call, @NonNull Throwable t) {
                Log.w(TAG, "Lỗi kết nối server, sử dụng dữ liệu offline cache/mặc định: " + t.getMessage());
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    List<CategoryEntity> allFromDb = categoryDao.getCategoriesForUser(sessionManager.getCurrentUserId());
                    if (allFromDb != null && !allFromDb.isEmpty()) {
                        List<CategoryModel> list = new ArrayList<>();
                        for (CategoryEntity entity : allFromDb) {
                            list.add(entity.toModel());
                        }
                        liveData.postValue(list);
                    } else {
                        liveData.postValue(getDefaultCategories());
                    }
                });
            }
        });

        return liveData;
    }

    public void updateCategoryHighScore(int categoryId, int newScore) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.updateHighScore(categoryId, newScore);
        });
    }

    public static List<CategoryModel> getDefaultCategories() {
        List<CategoryModel> list = new ArrayList<>();
        list.add(new CategoryModel(1, "Lập trình Java & OOP", "Lập trình đối tượng, Java Core, JVM & Collections", "ic_terminal", "#2563EB", 10, 95));
        list.add(new CategoryModel(2, "Tiếng Anh Chuyên ngành IT", "Từ vựng kỹ thuật, IELTS Reading & Academic English", "ic_menu_book", "#15803D", 10, 80));
        list.add(new CategoryModel(3, "Cơ sở dữ liệu & SQL", "RDBMS, Truy vấn SQL, Index, Khóa chính, Chuẩn hóa", "ic_database", "#4F46E5", 10, 70));
        list.add(new CategoryModel(4, "Khoa học & Trí thức chung", "Logic, Trí thông minh, Lịch sử công nghệ & Xã hội", "ic_psychology", "#0D9488", 10, 85));
        list.add(new CategoryModel(5, "Cấu trúc dữ liệu & Giải thuật", "Array, LinkedList, Stack, Queue, Tree & Sorting", "ic_code", "#F59E0B", 10, 60));
        list.add(new CategoryModel(6, "Mạng máy tính & Bảo mật", "Mô hình OSI, TCP/IP, DNS, HTTP, An toàn thông tin", "ic_network", "#EC4899", 10, 75));
        return list;
    }
}
