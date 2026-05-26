package com.cafeteria.mobile.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.cafeteria.mobile.R;
import com.cafeteria.mobile.adapter.MenuAdapter;
import com.cafeteria.mobile.api.RetrofitClient;
import com.cafeteria.mobile.database.AppDatabase;
import com.cafeteria.mobile.model.MenuItem;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuFragment extends Fragment {
    private RecyclerView recyclerView;
    private MenuAdapter adapter;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private AppDatabase database;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu, container, false);
        
        recyclerView = view.findViewById(R.id.recyclerViewMenu);
        progressBar = view.findViewById(R.id.progressBar);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        database = AppDatabase.getInstance(getContext());

        swipeRefresh.setOnRefreshListener(this::fetchMenu);

        // FETCH DATA FROM SERVER
        fetchMenu();
        
        return view;
    }

    private void fetchMenu() {
        if (!swipeRefresh.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }
        
        RetrofitClient.getApiService().getWeeklyMenu("all").enqueue(new Callback<List<MenuItem>>() {
            @Override
            public void onResponse(Call<List<MenuItem>> call, Response<List<MenuItem>> response) {
                swipeRefresh.setRefreshing(false);
                progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    List<MenuItem> items = response.body();
                    updateUI(items);
                    saveToOffline(items);
                } else {
                    loadFromOffline();
                }
            }

            @Override
            public void onFailure(Call<List<MenuItem>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                progressBar.setVisibility(View.GONE);
                
                loadFromOffline();
                Toast.makeText(getContext(), "Offline: Showing cached menu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(List<MenuItem> items) {
        adapter = new MenuAdapter(items);
        recyclerView.setAdapter(adapter);
    }

    private void saveToOffline(List<MenuItem> items) {
        new Thread(() -> {
            database.menuDao().deleteAll();
            database.menuDao().insertAll(items);
        }).start();
    }

    private void loadFromOffline() {
        new Thread(() -> {
            List<MenuItem> cachedItems = database.menuDao().getAllMenu();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    updateUI(cachedItems);
                    if (cachedItems.isEmpty()) {
                        Toast.makeText(getContext(), "No cached data available", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }
}
