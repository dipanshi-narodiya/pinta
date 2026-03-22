package com.pinta.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.pinta.app.R;
import com.pinta.app.models.Pin;
import com.pinta.app.utils.FirebaseHelper;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CreatePinActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private TextInputEditText etTitle, etDescription, etLink, etTag;
    private MaterialButton btnAddTag, btnCreate;
    private ChipGroup chipGroupTags;
    private LinearProgressIndicator progressBar;
    private MaterialToolbar toolbar;

    private Uri selectedImageUri;
    private final List<String> tags = new ArrayList<>();
    private final FirebaseHelper firebase = FirebaseHelper.getInstance();

    private final ActivityResultLauncher<String> pickImageLauncher =
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) startCrop(uri);
        });

    private final ActivityResultLauncher<String> requestPermissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) pickImageLauncher.launch("image/*");
            else showToast("Permission needed to pick image");
        });

    private final ActivityResultLauncher<Intent> cropLauncher =
        registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri croppedUri = UCrop.getOutput(result.getData());
                if (croppedUri != null) {
                    selectedImageUri = croppedUri;
                    Glide.with(this).load(croppedUri).centerCrop().into(ivPreview);
                }
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_pin);

        initViews();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        toolbar.setTitle("Create Pin");

        ivPreview = findViewById(R.id.iv_preview);
        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        etLink = findViewById(R.id.et_link);
        etTag = findViewById(R.id.et_tag);
        btnAddTag = findViewById(R.id.btn_add_tag);
        btnCreate = findViewById(R.id.btn_create);
        chipGroupTags = findViewById(R.id.chip_group_tags);
        progressBar = findViewById(R.id.progress_bar);

        ivPreview.setOnClickListener(v -> checkAndPickImage());
        btnAddTag.setOnClickListener(v -> addTag());
        btnCreate.setOnClickListener(v -> createPin());
    }

    private void checkAndPickImage() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            ? Manifest.permission.READ_MEDIA_IMAGES
            : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            pickImageLauncher.launch("image/*");
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void startCrop(Uri sourceUri) {
        Uri destUri = Uri.fromFile(new File(getCacheDir(), "pinta_crop_" + System.currentTimeMillis() + ".jpg"));
        UCrop.Options options = new UCrop.Options();
        options.setCompressionQuality(85);
        options.setToolbarColor(ContextCompat.getColor(this, R.color.pinta_red));
        options.setStatusBarColor(ContextCompat.getColor(this, R.color.pinta_red_dark));
        options.setActiveControlsWidgetColor(ContextCompat.getColor(this, R.color.pinta_red));

        Intent cropIntent = UCrop.of(sourceUri, destUri)
            .withOptions(options)
            .withAspectRatio(2, 3)
            .getIntent(this);
        cropLauncher.launch(cropIntent);
    }

    private void addTag() {
        String tag = etTag.getText() != null ? etTag.getText().toString().trim() : "";
        if (TextUtils.isEmpty(tag) || tags.contains(tag)) return;
        if (tags.size() >= 5) { showToast("Max 5 tags"); return; }

        tags.add(tag);
        Chip chip = new Chip(this);
        chip.setText(tag);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            tags.remove(tag);
            chipGroupTags.removeView(chip);
        });
        chipGroupTags.addView(chip);
        etTag.setText("");
    }

    private void createPin() {
        if (selectedImageUri == null) { showToast("Please select an image"); return; }

        String title = getStr(etTitle);
        String description = getStr(etDescription);
        String link = getStr(etLink);

        if (TextUtils.isEmpty(title)) { etTitle.setError("Title required"); return; }

        com.google.firebase.auth.FirebaseUser user = firebase.getCurrentUser();
        if (user == null) return;

        showLoading(true);

        firebase.uploadImage(selectedImageUri, "pins", new FirebaseHelper.OnCompleteListener<String>() {
            @Override public void onSuccess(String imageUrl) {
                Pin pin = new Pin(
                    title, description, imageUrl,
                    user.getUid(),
                    user.getDisplayName() != null ? user.getDisplayName() : "User",
                    user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "",
                    "", "General"
                );
                pin.setLink(link);
                pin.setTags(tags);

                firebase.createPin(pin, new FirebaseHelper.OnCompleteListener<String>() {
                    @Override public void onSuccess(String pinId) {
                        showLoading(false);
                        showToast("Pin created!");
                        finish();
                    }
                    @Override public void onFailure(String e) {
                        showLoading(false);
                        showToast("Failed: " + e);
                    }
                });
            }
            @Override public void onFailure(String e) {
                showLoading(false);
                showToast("Upload failed: " + e);
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnCreate.setEnabled(!show);
    }

    private String getStr(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
