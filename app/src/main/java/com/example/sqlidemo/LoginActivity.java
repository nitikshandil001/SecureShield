package com.example.sqlidemo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    TextInputLayout tilUser, tilPass;
    TextInputEditText etUser, etPass;
    TextView tvBanner;
    SwitchCompat swSecure;
    MaterialButton btnLogin;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DBHelper(this);
        tilUser = findViewById(R.id.tilUser);
        tilPass = findViewById(R.id.tilPass);
        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        tvBanner = findViewById(R.id.tvBanner);
        swSecure = findViewById(R.id.swSecure);
        btnLogin = findViewById(R.id.btnLogin);

        updateBanner();
        swSecure.setOnCheckedChangeListener((b, checked) -> updateBanner());
        btnLogin.setOnClickListener(v -> doLogin());
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void updateBanner() {
        if (swSecure.isChecked()) {
            tvBanner.setText("🛡  SECURE MODE  •  Prepared Statements ON");
            tvBanner.setTextColor(getColor(R.color.green));
            tvBanner.setBackgroundResource(R.drawable.bg_round_green_light);
        } else {
            tvBanner.setText("⚠  VULNERABLE MODE  •  String Concatenation");
            tvBanner.setTextColor(getColor(R.color.red));
            tvBanner.setBackgroundResource(R.drawable.bg_round_red_light);
        }
    }

    private void doLogin() {
        String u = etUser.getText() == null ? "" : etUser.getText().toString().trim();
        String p = etPass.getText() == null ? "" : etPass.getText().toString();

        tilUser.setError(null);
        tilPass.setError(null);
        if (u.isEmpty()) { tilUser.setError("Enter your username"); return; }
        if (p.isEmpty()) { tilPass.setError("Enter your password"); return; }

        String hash = SecurityUtils.sha256(p);
        boolean secure = swSecure.isChecked();
        String mode = secure ? "SECURE" : "VULNERABLE";
        boolean injected = SecurityUtils.looksLikeInjection(u);

        try {
            User user = secure ? db.loginSecure(u, hash) : db.loginVulnerable(u, hash);

            if (user != null) {
                if (!secure && injected) {
                    db.addLog(mode, u, "BREACH", "Authentication bypassed. Logged in as " + user.username);
                } else {
                    db.addLog(mode, u, "SUCCESS", "Logged in as " + user.username);
                }
                Intent i = new Intent(this, DashboardActivity.class);
                i.putExtra("username", user.username);
                i.putExtra("fullName", user.fullName);
                i.putExtra("role", user.role);
                i.putExtra("mode", mode);
                startActivity(i);
                finish();
            } else {
                if (injected) {
                    db.addLog(mode, u, "ATTACK BLOCKED", "Injection pattern treated as plain text");
                    Snackbar.make(findViewById(android.R.id.content),
                            "🛡 SQL injection attempt blocked", Snackbar.LENGTH_LONG).show();
                } else {
                    db.addLog(mode, u, "FAILED", "Invalid credentials");
                    Snackbar.make(findViewById(android.R.id.content),
                            "Invalid username or password", Snackbar.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            db.addLog(mode, u, "SQL ERROR", String.valueOf(e.getMessage()));
            Snackbar.make(findViewById(android.R.id.content),
                    "Database error: " + e.getMessage(), Snackbar.LENGTH_LONG).show();
        }
    }
}
