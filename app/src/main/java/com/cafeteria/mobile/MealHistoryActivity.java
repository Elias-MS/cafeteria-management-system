package com.cafeteria.mobile;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.cafeteria.mobile.data.CafeteriaRepository;
import com.cafeteria.mobile.model.MealRecord;
import java.util.ArrayList;
import java.util.List;

public class MealHistoryActivity extends AppCompatActivity {
    private ListView listView;
    private ProgressBar progressBar;
    private CafeteriaRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_history);

        listView = findViewById(R.id.listView);
        progressBar = findViewById(R.id.progress_loader); // Assuming you have a progress bar in layout
        
        repository = new CafeteriaRepository(this);

        String id = getIntent().getStringExtra("ID");
        if (id != null) {
            fetchHistory(id);
        } else {
            Toast.makeText(this, "Error: No ID found", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchHistory(String id) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        
        repository.syncMealHistory(id, records -> {
            runOnUiThread(() -> {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                
                if (records != null && !records.isEmpty()) {
                    List<String> displayList = new ArrayList<>();
                    for (MealRecord record : records) {
                        displayList.add("Meal: " + record.mealType + "\nDate: " + record.date);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
                    listView.setAdapter(adapter);
                } else {
                    Toast.makeText(this, "No meal history found", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}