package com.cafeteria.mobile.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.cafeteria.mobile.R;

import com.cafeteria.mobile.api.RetrofitClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedbackFragment extends Fragment {

    private Spinner spinnerMealType;
    private RatingBar ratingBar;
    private EditText etComment;
    private Button btnSubmit;
    private TextView tvSuccess;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_feedback, container, false);

        spinnerMealType = view.findViewById(R.id.spinnerMealType);
        ratingBar = view.findViewById(R.id.ratingBar);
        etComment = view.findViewById(R.id.etComment);
        btnSubmit = view.findViewById(R.id.btnSubmitFeedback);
        tvSuccess = view.findViewById(R.id.tvFeedbackSuccess);

        // Setup meal type spinner
        String[] mealTypes = {"Breakfast", "Lunch", "Dinner"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, mealTypes);
        spinnerMealType.setAdapter(adapter);

        btnSubmit.setOnClickListener(v -> submitFeedback());

        return view;
    }

    private void submitFeedback() {
        String mealType = spinnerMealType.getSelectedItem().toString();
        int rating = (int) ratingBar.getRating();
        String comment = etComment.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(getContext(), "Please select a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sp = requireContext().getSharedPreferences("UserSession", 0);
        String studentId = sp.getString("STUDENT_ID", "");

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting...");

        RetrofitClient.getApiService().submitFeedback(studentId, mealType, rating, comment).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit Feedback");
                
                if (response.isSuccessful()) {
                    tvSuccess.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Feedback saved to database!", Toast.LENGTH_SHORT).show();
                    
                    etComment.setText("");
                    ratingBar.setRating(3);
                    
                    etComment.postDelayed(() -> tvSuccess.setVisibility(View.GONE), 3000);
                } else {
                    Toast.makeText(getContext(), "Failed to save feedback", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit Feedback");
                Toast.makeText(getContext(), "Network error: Feedback not saved", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
