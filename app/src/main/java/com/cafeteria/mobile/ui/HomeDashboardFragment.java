package com.cafeteria.mobile.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.cafeteria.mobile.R;
import com.cafeteria.mobile.data.CafeteriaRepository;
import com.cafeteria.mobile.model.Announcement;
import com.cafeteria.mobile.utils.NetworkUtils;

import java.util.List;

public class HomeDashboardFragment extends Fragment {

    private ImageView imgProfile;
    private TextView tvWelcome, tvType, tvNoAnnouncements, tvHomeBanner;
    private LinearLayout announcementsContainer;
    private ProgressBar progressAnnouncements;
    private CafeteriaRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_dashboard, container, false);

        imgProfile            = view.findViewById(R.id.imgProfile);
        tvWelcome             = view.findViewById(R.id.tvWelcome);
        tvType                = view.findViewById(R.id.tvType);
        announcementsContainer = view.findViewById(R.id.announcementsContainer);
        tvNoAnnouncements     = view.findViewById(R.id.tvNoAnnouncements);
        progressAnnouncements = view.findViewById(R.id.progressAnnouncements);
        tvHomeBanner          = view.findViewById(R.id.tvHomeBanner);

        repository = new CafeteriaRepository(requireContext());

        // Show offline banner if no network
        if (tvHomeBanner != null) {
            boolean online = NetworkUtils.isOnline(requireContext());
            tvHomeBanner.setVisibility(online ? View.GONE : View.VISIBLE);
        }

        loadProfile();
        fetchAnnouncements();

        return view;
    }

    private void loadProfile() {
        SharedPreferences sp = requireContext().getSharedPreferences("UserSession", 0);
        String name = sp.getString("STUDENT_NAME", "Student");
        String type = sp.getString("STUDENT_TYPE", "");
        String photoPath = sp.getString("PHOTO", null);

        tvWelcome.setText("Welcome, " + name);
        tvType.setText(type != null && !type.isEmpty() ? type : "Student");

        if (photoPath != null && !photoPath.isEmpty()) {
            String cleanPath = photoPath.startsWith("/") ? photoPath.substring(1) : photoPath;
            String fullPhotoUrl = com.cafeteria.mobile.api.RetrofitClient.BASE_URL + cleanPath;
            Glide.with(this)
                    .load(fullPhotoUrl)
                    .placeholder(R.drawable.ic_account_circle)
                    .error(R.drawable.ic_account_circle)
                    .circleCrop()
                    .into(imgProfile);
        }
    }

    private void fetchAnnouncements() {
        progressAnnouncements.setVisibility(View.VISIBLE);
        repository.syncAnnouncements(announcements -> {
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                progressAnnouncements.setVisibility(View.GONE);
                announcementsContainer.removeAllViews();
                
                if (announcements != null && !announcements.isEmpty()) {
                    tvNoAnnouncements.setVisibility(View.GONE);
                    for (Announcement msg : announcements) {
                        addAnnouncementCard(msg.title, msg.body, msg.date);
                    }
                } else {
                    tvNoAnnouncements.setVisibility(View.VISIBLE);
                    tvNoAnnouncements.setText("No announcements available");
                }
            });
        });
    }

    private void addAnnouncementCard(String titleStr, String bodyStr, String dateStr) {
        View card = LayoutInflater.from(getContext()).inflate(R.layout.item_announcement, announcementsContainer, false);
        TextView title = card.findViewById(R.id.tvAnnouncementTitle);
        TextView body = card.findViewById(R.id.tvAnnouncementBody);
        TextView date = card.findViewById(R.id.tvAnnouncementDate);

        title.setText(titleStr != null ? titleStr : "Announcement");
        body.setText(bodyStr != null ? bodyStr : "");
        date.setText(dateStr != null ? dateStr : "");

        announcementsContainer.addView(card);
    }
}
