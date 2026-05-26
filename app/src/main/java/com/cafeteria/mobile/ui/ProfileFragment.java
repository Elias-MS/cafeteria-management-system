package com.cafeteria.mobile.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.cafeteria.mobile.EditProfileActivity;
import com.cafeteria.mobile.LoginActivity;
import com.cafeteria.mobile.R;
import com.cafeteria.mobile.api.RetrofitClient;
import com.cafeteria.mobile.utils.NetworkUtils;

import android.content.res.Configuration;
import android.content.res.Resources;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private SharedPreferences sp;
    private TextView tvName, tvId, tvDept, tvType, tvOfflineBanner;
    private ImageView imgProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        imgProfile     = view.findViewById(R.id.imgProfileCard);
        tvName         = view.findViewById(R.id.tvProfileName);
        tvId           = view.findViewById(R.id.tvProfileId);
        tvDept         = view.findViewById(R.id.tvProfileDept);
        tvType         = view.findViewById(R.id.tvProfileType);
        tvOfflineBanner = view.findViewById(R.id.tvOfflineBanner);
        Button btnLogout = view.findViewById(R.id.btnLogout);
        
        // NEW: Edit Profile and Language
        View btnEditProfile = view.findViewById(R.id.btnEditProfile);
        View layoutAmharic = view.findViewById(R.id.layoutLangAmharic);
        View layoutTigrinya = view.findViewById(R.id.layoutLangTigrinya);
        View layoutEnglish = view.findViewById(R.id.layoutLangEnglish);

        sp = requireContext().getSharedPreferences("UserSession", 0);
        
        updateUI();
        showOfflineBannerIfNeeded();
        syncProfile();

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        layoutAmharic.setOnClickListener(v -> setLocale("am"));
        layoutTigrinya.setOnClickListener(v -> setLocale("ti"));
        layoutEnglish.setOnClickListener(v -> setLocale("en"));

        btnLogout.setOnClickListener(v -> {
            sp.edit().clear().apply();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private void updateUI() {
        if (tvName == null || sp == null) return;
        tvName.setText(sp.getString("STUDENT_NAME", "Unknown"));
        tvId.setText(sp.getString("STUDENT_ID", "N/A"));
        tvDept.setText(sp.getString("DEPARTMENT", "N/A"));
        tvType.setText(sp.getString("STUDENT_TYPE", "Regular"));

        String photoPath = sp.getString("PHOTO", null);
        if (photoPath != null && !photoPath.isEmpty() && imgProfile != null) {
            String cleanPath = photoPath.startsWith("/") ? photoPath.substring(1) : photoPath;
            String fullPhotoUrl = RetrofitClient.BASE_URL + cleanPath;
            
            Glide.with(this)
                    .load(fullPhotoUrl)
                    .placeholder(R.drawable.ic_account_circle)
                    .error(R.drawable.ic_account_circle)
                    .circleCrop()
                    .into(imgProfile);
        }
    }

    private void showOfflineBannerIfNeeded() {
        if (tvOfflineBanner == null) return;
        // Use the updated NetworkUtils logic
        boolean online = com.cafeteria.mobile.utils.NetworkUtils.isOnline(requireContext());
        tvOfflineBanner.setVisibility(online ? View.GONE : View.VISIBLE);
    }

    /**
     * When online: fetches latest profile from the server, updates SharedPreferences,
     * AND refreshes the cached_students row so the next offline login stays current.
     */
    private void syncProfile() {
        String id = sp.getString("STUDENT_ID", "");
        if (id.isEmpty()) return;

        RetrofitClient.getApiService().getStudentInfo(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, Object>> call, @NonNull Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> data = response.body();
                    SharedPreferences.Editor editor = sp.edit();
                    editor.putString("STUDENT_NAME", (String) data.get("name"));
                    editor.putString("PHOTO", (String) data.get("photo"));
                    editor.putString("DEPARTMENT", (String) data.get("dept"));
                    editor.putString("STUDENT_TYPE", (String) data.get("type"));
                    editor.putString("ACCOUNT_STATUS", (String) data.get("status"));
                    editor.apply();

                    // Keep cached_students row up to date for offline login freshness
                    updateCachedStudent(id, data);

                    if (isAdded()) updateUI();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, Object>> call, @NonNull Throwable t) {
                // Offline – UI already shows cached data from SharedPreferences; nothing to do.
            }
        });
    }

    /** Background thread: update Room row without blocking the UI. */
    private void updateCachedStudent(String studentIdStr, Map<String, Object> data) {
        new Thread(() -> {
            try {
                int sid = Integer.parseInt(studentIdStr);
                com.cafeteria.mobile.database.AppDatabase db =
                        com.cafeteria.mobile.database.AppDatabase.getInstance(requireContext());
                com.cafeteria.mobile.model.CachedStudent existing =
                        db.cachedStudentDao().findById(sid);
                if (existing != null) {
                    existing.studentName   = (String) data.get("name");
                    existing.photo         = (String) data.get("photo");
                    existing.department    = (String) data.get("dept");
                    existing.studentType   = (String) data.get("type");
                    existing.accountStatus = (String) data.get("status");
                    db.cachedStudentDao().insertOrUpdate(existing);
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private void setLocale(String lang) {
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());
        requireActivity().recreate();
    }
}
