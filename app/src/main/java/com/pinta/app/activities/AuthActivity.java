package com.pinta.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.pinta.app.R;
import com.pinta.app.utils.FirebaseHelper;

public class AuthActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private TextInputLayout tilName, tilEmail, tilPassword;
    private TextInputEditText etName, etEmail, etPassword;
    private MaterialButton btnSubmit;
    private CircularProgressIndicator progressIndicator;
    private boolean isLoginMode = true;

    private final FirebaseHelper firebase = FirebaseHelper.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        initViews();
        setupTabs();
        setupButton();
    }

    private void initViews() {
        tabLayout = findViewById(R.id.tab_layout);
        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnSubmit = findViewById(R.id.btn_submit);
        progressIndicator = findViewById(R.id.progress_indicator);
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("Login"));
        tabLayout.addTab(tabLayout.newTab().setText("Sign Up"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                isLoginMode = tab.getPosition() == 0;
                tilName.setVisibility(isLoginMode ? View.GONE : View.VISIBLE);
                btnSubmit.setText(isLoginMode ? "Login" : "Create Account");
                clearErrors();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupButton() {
        btnSubmit.setOnClickListener(v -> {
            if (isLoginMode) performLogin();
            else performSignUp();
        });
    }

    private void performLogin() {
        String email = getStr(etEmail);
        String password = getStr(etPassword);

        if (!validateEmail(email) || !validatePassword(password)) return;

        showLoading(true);
        firebase.signIn(email, password, new FirebaseHelper.OnCompleteListener<Void>() {
            @Override public void onSuccess(Void result) {
                showLoading(false);
                goToMain();
            }
            @Override public void onFailure(String error) {
                showLoading(false);
                showError(error);
            }
        });
    }

    private void performSignUp() {
        String name = getStr(etName);
        String email = getStr(etEmail);
        String password = getStr(etPassword);

        if (TextUtils.isEmpty(name)) { tilName.setError("Name required"); return; }
        if (!validateEmail(email) || !validatePassword(password)) return;

        showLoading(true);
        firebase.signUp(email, password, name, new FirebaseHelper.OnCompleteListener<Void>() {
            @Override public void onSuccess(Void result) {
                showLoading(false);
                goToMain();
            }
            @Override public void onFailure(String error) {
                showLoading(false);
                showError(error);
            }
        });
    }

    private boolean validateEmail(String email) {
        if (TextUtils.isEmpty(email)) { tilEmail.setError("Email required"); return false; }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Invalid email"); return false;
        }
        tilEmail.setError(null);
        return true;
    }

    private boolean validatePassword(String password) {
        if (TextUtils.isEmpty(password)) { tilPassword.setError("Password required"); return false; }
        if (password.length() < 6) { tilPassword.setError("Min 6 characters"); return false; }
        tilPassword.setError(null);
        return true;
    }

    private String getStr(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void showLoading(boolean show) {
        progressIndicator.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!show);
    }

    private void clearErrors() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
    }

    private void showError(String msg) {
        Toast.makeText(this, msg != null ? msg : "Something went wrong", Toast.LENGTH_LONG).show();
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
