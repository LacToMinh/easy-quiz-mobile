package com.easyquiz.ViewModel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.easyquiz.Domain.LeaderboardModel;
import com.easyquiz.Network.ApiClient;
import com.easyquiz.Network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LeaderboardViewModel extends AndroidViewModel {
    private final ApiService apiService;
    private final MutableLiveData<LeaderboardModel> leaderboardLiveData = new MutableLiveData<>();

    public LeaderboardViewModel(@NonNull Application application) {
        super(application);
        this.apiService = ApiClient.getApiService(application);
    }

    public LiveData<LeaderboardModel> loadLeaderboard() {
        apiService.getLeaderboard().enqueue(new Callback<LeaderboardModel>() {
            @Override
            public void onResponse(Call<LeaderboardModel> call, Response<LeaderboardModel> response) {
                if (response.isSuccessful() && response.body() != null) {
                    leaderboardLiveData.setValue(response.body());
                } else {
                    leaderboardLiveData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<LeaderboardModel> call, Throwable t) {
                leaderboardLiveData.setValue(null);
            }
        });
        return leaderboardLiveData;
    }
}
