package com.cafeteria.mobile;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cafeteria.mobile.api.RetrofitClient;
import com.cafeteria.mobile.database.AppDatabase;
import com.cafeteria.mobile.database.CachedStudentDao;
import com.cafeteria.mobile.model.CachedStudent;
import com.cafeteria.mobile.model.User;
import com.cafeteria.mobile.utils.NetworkUtils;
import com.cafeteria.mobile.utils.PasswordUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etStudentId, etPassword;
    private Button btnLogin;

    // Triple-click detection on title
    private int titleClickCount = 0;
    private long lastClickTime  = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Load saved server IP/port from SharedPreferences (or fall back to default)
        RetrofitClient.initialize(this);

        // Auto-skip login if already logged in
        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (sp.getString("STUDENT_ID", null) != null) {
            navigateToHome();
            return;
        }

        etStudentId = findViewById(R.id.etStudentId);
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);

        // ── Triple-click on "Student Portal" title → secret server settings ──
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            if (now - lastClickTime > 2000) {
                titleClickCount = 0; // reset if gap > 2 s
            }
            lastClickTime = now;
            titleClickCount++;
            if (titleClickCount >= 3) {
                titleClickCount = 0;
                showServerConfigDialog();
            }
        });

        btnLogin.setOnClickListener(v -> {
            String studentId = etStudentId.getText().toString().trim();
            String password  = etPassword.getText().toString().trim();

            if (studentId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogin.setEnabled(false);
            btnLogin.setText("Signing in...");

            if (NetworkUtils.isOnline(this)) {
                performOnlineLogin(studentId, password);
            } else {
                performOfflineLogin(studentId, password);
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SECRET SERVER CONFIG DIALOG  (triple-tap title to open)
    // ─────────────────────────────────────────────────────────────────────────
    private void showServerConfigDialog() {
        String currentIp   = RetrofitClient.getSavedIp(this);
        String currentPort = RetrofitClient.getSavedPort(this);

        // Build dialog layout programmatically
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(20 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, pad);

        TextView ipLabel = new TextView(this);
        ipLabel.setText("Server IP Address:");
        ipLabel.setTextColor(Color.BLACK);
        layout.addView(ipLabel);

        EditText etIp = new EditText(this);
        etIp.setText(currentIp);
        etIp.setTextColor(Color.BLACK);
        etIp.setHint("e.g. 10.189.34.38");
        layout.addView(etIp);

        TextView portLabel = new TextView(this);
        portLabel.setText("Server Port:");
        portLabel.setTextColor(Color.BLACK);
        portLabel.setPadding(0, pad / 2, 0, 0);
        layout.addView(portLabel);

        EditText etPort = new EditText(this);
        etPort.setText(currentPort);
        etPort.setTextColor(Color.BLACK);
        etPort.setHint("e.g. 7021");
        etPort.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etPort);

        // Current URL info
        TextView tvCurrent = new TextView(this);
        tvCurrent.setText("Current: " + RetrofitClient.getCurrentBaseUrl());
        tvCurrent.setTextColor(Color.GRAY);
        tvCurrent.setTextSize(11);
        tvCurrent.setPadding(0, pad / 2, 0, 0);
        layout.addView(tvCurrent);

        new AlertDialog.Builder(this)
                .setTitle("⚙️  Server Configuration")
                .setView(layout)
                .setPositiveButton("Save & Reconnect", (d, w) -> {
                    String newIp   = etIp.getText().toString().trim();
                    String newPort = etPort.getText().toString().trim();

                    if (newIp.isEmpty() || newPort.isEmpty()) {
                        Toast.makeText(this, "IP and Port cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    RetrofitClient.updateServerAddress(this, newIp, newPort);
                    Toast.makeText(this,
                            "Server updated to " + newIp + ":" + newPort,
                            Toast.LENGTH_LONG).show();
                })
                .setNeutralButton("Reset Default", (d, w) -> {
                    RetrofitClient.updateServerAddress(this,
                            RetrofitClient.DEFAULT_IP,
                            RetrofitClient.DEFAULT_PORT);
                    Toast.makeText(this,
                            "Reset to " + RetrofitClient.DEFAULT_IP + ":" + RetrofitClient.DEFAULT_PORT,
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ONLINE LOGIN  →  server  →  cache credentials  →  go home
    // ─────────────────────────────────────────────────────────────────────────
    private void performOnlineLogin(String studentId, String password) {
        RetrofitClient.getApiService().login(studentId, password).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                resetButton();

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    if ("success".equalsIgnoreCase(user.getStatus())) {
                        saveSession(user);
                        cacheCredentials(user, password);
                        Toast.makeText(LoginActivity.this,
                                "Welcome, " + user.getStudentName() + "!", Toast.LENGTH_SHORT).show();
                        navigateToHome();
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Error: " + user.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this,
                            "Login failed — check credentials", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                resetButton();
                // Server unreachable → try offline cache
                Toast.makeText(LoginActivity.this,
                        "Server unreachable — trying offline…\n" + t.getMessage(),
                        Toast.LENGTH_LONG).show();
                performOfflineLogin(
                        etStudentId.getText().toString().trim(),
                        etPassword.getText().toString().trim());
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // OFFLINE LOGIN  →  check local Room database
    // ─────────────────────────────────────────────────────────────────────────
    private void performOfflineLogin(String studentId, String password) {
        new Thread(() -> {
            try {
                int id = Integer.parseInt(studentId);
                CachedStudentDao dao = AppDatabase.getInstance(this).cachedStudentDao();
                CachedStudent cached = dao.findById(id);

                runOnUiThread(() -> {
                    resetButton();

                    if (cached == null) {
                        Toast.makeText(this,
                                "No offline data. Connect to Wi-Fi and log in once first.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String inputHash = PasswordUtils.sha256(password);
                    if (!inputHash.equals(cached.passwordHash)) {
                        Toast.makeText(this, "Incorrect password (offline mode)",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!"Active".equalsIgnoreCase(cached.accountStatus)) {
                        Toast.makeText(this, "Your account is not active.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    saveSessionFromCache(cached);
                    Toast.makeText(this,
                            "Offline mode — Welcome, " + cached.studentName + "!",
                            Toast.LENGTH_SHORT).show();
                    navigateToHome();
                });

            } catch (NumberFormatException e) {
                runOnUiThread(() -> {
                    resetButton();
                    Toast.makeText(this, "Invalid Student ID format", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────
    private void cacheCredentials(User user, String plainPassword) {
        new Thread(() -> {
            try {
                int id = Integer.parseInt(user.getStudentId());
                CachedStudent cached = new CachedStudent(
                        id,
                        user.getStudentName(),
                        user.getDepartment(),
                        user.getStudentType(),
                        user.getPhoto(),
                        user.getAccountStatus(),
                        PasswordUtils.sha256(plainPassword)
                );
                AppDatabase.getInstance(this).cachedStudentDao().insertOrUpdate(cached);
            } catch (NumberFormatException ignored) {}
        }).start();
    }

    private void saveSession(User user) {
        SharedPreferences.Editor editor =
                getSharedPreferences("UserSession", MODE_PRIVATE).edit();
        editor.putString("STUDENT_ID",     user.getStudentId());
        editor.putString("STUDENT_NAME",   user.getStudentName());
        editor.putString("DEPARTMENT",     user.getDepartment());
        editor.putString("STUDENT_TYPE",   user.getStudentType());
        editor.putString("PHOTO",          user.getPhoto());
        editor.putString("ACCOUNT_STATUS", user.getAccountStatus());
        editor.apply();
    }

    private void saveSessionFromCache(CachedStudent cached) {
        SharedPreferences.Editor editor =
                getSharedPreferences("UserSession", MODE_PRIVATE).edit();
        editor.putString("STUDENT_ID",     String.valueOf(cached.studentId));
        editor.putString("STUDENT_NAME",   cached.studentName);
        editor.putString("DEPARTMENT",     cached.department);
        editor.putString("STUDENT_TYPE",   cached.studentType);
        editor.putString("PHOTO",          cached.photo);
        editor.putString("ACCOUNT_STATUS", cached.accountStatus);
        editor.apply();
    }

    private void resetButton() {
        btnLogin.setEnabled(true);
        btnLogin.setText("Sign In");
    }

    private void navigateToHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
