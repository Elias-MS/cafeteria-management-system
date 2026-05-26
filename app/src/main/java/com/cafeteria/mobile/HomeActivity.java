package com.cafeteria.mobile;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.cafeteria.mobile.ui.FeedbackFragment;
import com.cafeteria.mobile.ui.HomeDashboardFragment;
import com.cafeteria.mobile.ui.MenuFragment;
import com.cafeteria.mobile.ui.ProfileFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

public class HomeActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        checkConnectivity();

        bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            String title = "Student Portal";

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeDashboardFragment();
                title = "Student Portal";
            } else if (itemId == R.id.nav_menu) {
                selectedFragment = new MenuFragment();
                title = "Weekly Menu";
            } else if (itemId == R.id.nav_feedback) {
                selectedFragment = new FeedbackFragment();
                title = "Feedback";
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
                title = "My Profile";
            }

            if (selectedFragment != null) {
                toolbar.setTitle(title);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        // Load default fragment
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void checkConnectivity() {
        boolean isConnected = com.cafeteria.mobile.utils.NetworkUtils.isOnline(this);
        
        if (!isConnected) {
            Toast.makeText(this, "Offline Mode: Using cached data", Toast.LENGTH_LONG).show();
            if (toolbar != null) toolbar.setSubtitle("Offline Mode");
        } else {
            if (toolbar != null) toolbar.setSubtitle(null);
        }
    }
}