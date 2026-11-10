package com.easyquiz.Repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.Network.ApiClient;
import com.easyquiz.Network.ApiService;
import com.easyquiz.Network.Dto.AuthDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {
    private static final String TAG = "UserRepository";
    private final ApiService apiService;
    private final SessionManager sessionManager;

    public UserRepository(Context context) {
        this.apiService = ApiClient.getApiService(context);
        this.sessionManager = new SessionManager(context);
    }

    private UserModel getPresetUserForEmail(String email, String companion) {
        String lower = email != null ? email.toLowerCase().trim() : "";
        UserModel user;
        if (lower.contains("kobayashi")) {
            user = new UserModel(2, email, "S.Kobayashi", "panda", 4250, 14);
        } else if (lower.contains("elijah")) {
            user = new UserModel(3, email, "Elijah", "rocket", 3248, 10);
        } else if (lower.contains("chihiro")) {
            user = new UserModel(4, email, "Chihiro.Y", "cat", 1480, 5);
        } else if (lower.contains("minh")) {
            user = new UserModel(5, email, "Lạc Tô Minh", "lion", 2185, 7);
        } else {
            String name = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
            if (name.isEmpty()) name = "Alex Johnson";
            name = Character.toUpperCase(name.charAt(0)) + (name.length() > 1 ? name.substring(1) : "");
            user = new UserModel(1, email, name, "fox", 150, 5);
        }

        if (companion != null && !companion.isEmpty()) {
            user.setAvatarUrl(companion);
        }
        return user;
    }

    public LiveData<AuthDto.AuthResponse> login(String email, String password) {
        return login(email, password, null);
    }

    public LiveData<AuthDto.AuthResponse> login(String email, String password, String companion) {
        MutableLiveData<AuthDto.AuthResponse> liveData = new MutableLiveData<>();
        apiService.login(new AuthDto.LoginRequest(email, password)).enqueue(new Callback<AuthDto.AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthDto.AuthResponse> call, @NonNull Response<AuthDto.AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthDto.AuthResponse auth = response.body();
                    UserModel user = auth.getUser();
                    if (user != null) {
                        if (companion != null && !companion.isEmpty()) {
                            user.setAvatarUrl(companion);
                        }
                        sessionManager.saveUser(user);
                    }
                    sessionManager.saveAuthToken(auth.getAccessToken());
                    liveData.setValue(auth);
                } else if (response.code() == 400 || response.code() == 401) {
                    // Sai mật khẩu hoặc tài khoản không tồn tại trên server
                    liveData.setValue(null);
                } else {
                    // Fallback mock user if server error (500, 502, etc.)
                    UserModel user = getPresetUserForEmail(email, companion);
                    AuthDto.AuthResponse auth = new AuthDto.AuthResponse("Đăng nhập thành công", user, "mock_token_123");
                    sessionManager.saveAuthToken(auth.getAccessToken());
                    sessionManager.saveUser(user);
                    liveData.setValue(auth);
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthDto.AuthResponse> call, @NonNull Throwable t) {
                Log.w(TAG, "Kết nối server thất bại, kích hoạt chế độ đăng nhập offline demo: " + t.getMessage());
                UserModel user = getPresetUserForEmail(email, companion);
                AuthDto.AuthResponse auth = new AuthDto.AuthResponse("Đăng nhập thành công (Offline)", user, "mock_token_123");
                sessionManager.saveAuthToken(auth.getAccessToken());
                sessionManager.saveUser(user);
                liveData.setValue(auth);
            }
        });
        return liveData;
    }

    public LiveData<AuthDto.AuthResponse> register(String email, String password, String fullName, String avatarUrl) {
        MutableLiveData<AuthDto.AuthResponse> liveData = new MutableLiveData<>();
        final String chosenCompanion = (avatarUrl != null && !avatarUrl.isEmpty()) ? avatarUrl : "fox";
        apiService.register(new AuthDto.RegisterRequest(email, password, fullName, chosenCompanion)).enqueue(new Callback<AuthDto.AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthDto.AuthResponse> call, @NonNull Response<AuthDto.AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthDto.AuthResponse auth = response.body();
                    UserModel user = auth.getUser();
                    if (user != null) {
                        user.setAvatarUrl(chosenCompanion);
                        sessionManager.saveUser(user);
                    }
                    sessionManager.saveAuthToken(auth.getAccessToken());
                    liveData.setValue(auth);
                } else if (response.code() == 400 || response.code() == 409) {
                    // Email đã tồn tại hoặc dữ liệu không hợp lệ
                    liveData.setValue(null);
                } else {
                    // Fallback register if server error (500, 502, etc.)
                    UserModel user = new UserModel(1, email, fullName, chosenCompanion, 100, 1);
                    AuthDto.AuthResponse auth = new AuthDto.AuthResponse("Đăng ký thành công (Offline)", user, "mock_token_reg");
                    sessionManager.saveAuthToken(auth.getAccessToken());
                    sessionManager.saveUser(user);
                    liveData.setValue(auth);
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthDto.AuthResponse> call, @NonNull Throwable t) {
                Log.w(TAG, "Kết nối server thất bại, kích hoạt chế độ đăng ký offline demo: " + t.getMessage());
                UserModel user = new UserModel(1, email, fullName, chosenCompanion, 100, 1);
                AuthDto.AuthResponse auth = new AuthDto.AuthResponse("Đăng ký thành công (Offline)", user, "mock_token_reg");
                sessionManager.saveAuthToken(auth.getAccessToken());
                sessionManager.saveUser(user);
                liveData.setValue(auth);
            }
        });
        return liveData;
    }

    public LiveData<UserModel> loadProfile() {
        MutableLiveData<UserModel> liveData = new MutableLiveData<>();
        UserModel localUser = sessionManager.getUser();
        if (localUser != null) {
            liveData.setValue(localUser);
        } else {
            // Demo default profile
            localUser = new UserModel(1, "alex@easyquiz.com", "Alex Johnson", "fox", 150, 5);
            sessionManager.saveUser(localUser);
            liveData.setValue(localUser);
        }

        final UserModel cachedUser = localUser;
        apiService.getProfile().enqueue(new Callback<UserModel>() {
            @Override
            public void onResponse(@NonNull Call<UserModel> call, @NonNull Response<UserModel> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserModel serverUser = response.body();
                    if (cachedUser != null && cachedUser.getAvatarUrl() != null && !cachedUser.getAvatarUrl().isEmpty()) {
                        if (serverUser.getAvatarUrl() == null || serverUser.getAvatarUrl().isEmpty()) {
                            serverUser.setAvatarUrl(cachedUser.getAvatarUrl());
                        }
                    }
                    sessionManager.saveUser(serverUser);
                    liveData.setValue(serverUser);
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserModel> call, @NonNull Throwable t) {
                Log.w(TAG, "Lỗi tải thông tin cá nhân từ server: " + t.getMessage());
            }
        });
        return liveData;
    }

    public LiveData<LeaderboardModel> loadLeaderboard() {
        MutableLiveData<LeaderboardModel> liveData = new MutableLiveData<>();
        apiService.getLeaderboard().enqueue(new Callback<LeaderboardModel>() {
            @Override
            public void onResponse(@NonNull Call<LeaderboardModel> call, @NonNull Response<LeaderboardModel> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.setValue(response.body());
                } else {
                    liveData.setValue(createFallbackLeaderboard());
                }
            }

            @Override
            public void onFailure(@NonNull Call<LeaderboardModel> call, @NonNull Throwable t) {
                Log.w(TAG, "Lỗi tải bảng xếp hạng từ server, sử dụng fallback: " + t.getMessage());
                liveData.setValue(createFallbackLeaderboard());
            }
        });
        return liveData;
    }

    private LeaderboardModel createFallbackLeaderboard() {
        LeaderboardModel model = new LeaderboardModel();
        LeaderboardModel.Top3 top3 = new LeaderboardModel.Top3();

        LeaderboardModel.RankUser r1 = new LeaderboardModel.RankUser();
        r1.setRank(1);
        r1.setFullName("S.Kobayashi");
        r1.setCoins(4250);
        top3.setRank1(r1);

        LeaderboardModel.RankUser r2 = new LeaderboardModel.RankUser();
        r2.setRank(2);
        r2.setFullName("Elijah");
        r2.setCoins(3140);
        top3.setRank2(r2);

        LeaderboardModel.RankUser r3 = new LeaderboardModel.RankUser();
        r3.setRank(3);
        r3.setFullName("Chihiro.Y");
        r3.setCoins(1480);
        top3.setRank3(r3);

        model.setTop3(top3);
        return model;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }
}
