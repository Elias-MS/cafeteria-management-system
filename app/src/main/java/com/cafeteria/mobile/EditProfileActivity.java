package com.cafeteria.mobile;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cafeteria.mobile.api.RetrofitClient;
import com.cafeteria.mobile.database.AppDatabase;
import com.cafeteria.mobile.model.CachedStudent;
import com.cafeteria.mobile.utils.NetworkUtils;
import com.cafeteria.mobile.utils.PasswordUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView imgEditProfile;
    private EditText etCurrentPass, etNewPass, etConfirmPass;
    private Button btnSelectPhoto, btnUpdatePassword;
    private Uri selectedImageUri;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        imgEditProfile = findViewById(R.id.imgEditProfile);
        etCurrentPass = findViewById(R.id.etCurrentPassword);
        etNewPass = findViewById(R.id.etNewPassword);
        etConfirmPass = findViewById(R.id.etConfirmPassword);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword);

        SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        studentId = sp.getString("STUDENT_ID", "");

        // Load current photo
        String photoPath = sp.getString("PHOTO", "");
        if (!photoPath.isEmpty()) {
            String cleanPath = photoPath.startsWith("/") ? photoPath.substring(1) : photoPath;
            Glide.with(this).load(RetrofitClient.BASE_URL + cleanPath).circleCrop().into(imgEditProfile);
        }

        ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        imgEditProfile.setImageURI(selectedImageUri);
                        uploadPhoto();
                    }
                }
        );

        btnSelectPhoto.setOnClickListener(v -> {
            if (!NetworkUtils.isOnline(this)) {
                Toast.makeText(this, "Internet connection required for upload", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnUpdatePassword.setOnClickListener(v -> {
            if (!NetworkUtils.isOnline(this)) {
                Toast.makeText(this, "Internet connection required to change password", Toast.LENGTH_SHORT).show();
                return;
            }
            updatePassword();
        });
    }

    private void uploadPhoto() {
        if (selectedImageUri == null) return;

        try {
            File file = getFileFromUri(selectedImageUri);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part body = MultipartBody.Part.createFormData("photo", file.getName(), requestFile);
            RequestBody action = RequestBody.create(MediaType.parse("text/plain"), "updatePhoto");
            RequestBody id = RequestBody.create(MediaType.parse("text/plain"), studentId);

            RetrofitClient.getApiService().updateProfilePhoto(action, id, body).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(EditProfileActivity.this, R.string.success_update, Toast.LENGTH_SHORT).show();
                        syncProfileAndFinish();
                    } else {
                        Toast.makeText(EditProfileActivity.this, R.string.failed_update, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Toast.makeText(EditProfileActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updatePassword() {
        String oldPass = etCurrentPass.getText().toString();
        String newPass = etNewPass.getText().toString();
        String confirmPass = etConfirmPass.getText().toString();

        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getApiService().updatePassword("updatePassword", studentId, oldPass, newPass, confirmPass).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EditProfileActivity.this, R.string.success_update, Toast.LENGTH_SHORT).show();
                    // Update local hash for offline login
                    updateLocalPasswordHash(newPass);
                    syncProfileAndFinish();
                } else {
                    Toast.makeText(EditProfileActivity.this, R.string.failed_update, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateLocalPasswordHash(String newPass) {
        new Thread(() -> {
            try {
                int id = Integer.parseInt(studentId);
                AppDatabase db = AppDatabase.getInstance(this);
                CachedStudent cached = db.cachedStudentDao().findById(id);
                if (cached != null) {
                    cached.passwordHash = PasswordUtils.sha256(newPass);
                    db.cachedStudentDao().insertOrUpdate(cached);
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private void syncProfileAndFinish() {
        RetrofitClient.getApiService().getStudentInfo(studentId).enqueue(new Callback<java.util.Map<String, Object>>() {
            @Override
            public void onResponse(Call<java.util.Map<String, Object>> call, Response<java.util.Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.Map<String, Object> data = response.body();
                    SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sp.edit();
                    editor.putString("STUDENT_NAME", (String) data.get("name"));
                    editor.putString("PHOTO", (String) data.get("photo"));
                    editor.putString("DEPARTMENT", (String) data.get("dept"));
                    editor.putString("STUDENT_TYPE", (String) data.get("type"));
                    editor.putString("ACCOUNT_STATUS", (String) data.get("status"));
                    editor.apply();

                    // Sync local database as well
                    updateCachedStudent(studentId, data);
                }
                finish();
            }

            @Override
            public void onFailure(Call<java.util.Map<String, Object>> call, Throwable t) {
                finish();
            }
        });
    }

    private void updateCachedStudent(String idStr, java.util.Map<String, Object> data) {
        new Thread(() -> {
            try {
                int id = Integer.parseInt(idStr);
                AppDatabase db = AppDatabase.getInstance(this);
                CachedStudent existing = db.cachedStudentDao().findById(id);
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

    private File getFileFromUri(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File tempFile = new File(getCacheDir(), "upload_image.jpg");
        FileOutputStream outputStream = new FileOutputStream(tempFile);
        byte[] buffer = new byte[1024];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
        outputStream.flush();
        outputStream.close();
        inputStream.close();
        return tempFile;
    }
}
