package com.cafeteria.mobile.data;

import android.content.Context;
import com.cafeteria.mobile.api.RetrofitClient;
import com.cafeteria.mobile.database.AppDatabase;
import com.cafeteria.mobile.database.MenuDao;
import com.cafeteria.mobile.model.MenuItem;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuRepository {
    private MenuDao menuDao;

    public MenuRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        menuDao = db.menuDao();
    }

    public void syncMenuWithServer(SyncCallback callback) {
        RetrofitClient.getApiService().getWeeklyMenu("all").enqueue(new Callback<List<MenuItem>>() {
            @Override
            public void onResponse(Call<List<MenuItem>> call, Response<List<MenuItem>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    new Thread(() -> {
                        menuDao.deleteAll();
                        menuDao.insertAll(response.body());
                        callback.onSyncComplete(response.body());
                    }).start();
                }
            }

            @Override
            public void onFailure(Call<List<MenuItem>> call, Throwable t) {
                new Thread(() -> {
                    List<MenuItem> offlineData = menuDao.getAllMenuItems();
                    callback.onSyncComplete(offlineData);
                }).start();
            }
        });
    }

    public interface SyncCallback {
        void onSyncComplete(List<MenuItem> list);
    }
}
