package com.example.sqlidemo;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    TextInputLayout tilName, tilUser, tilPass, tilConfirm;
    TextInputEditText etName, etUser, etPass, etConfirm;
    LinearProgressIndicator pbStrength;
    TextView tvStrength;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DBHelper(this);
        tilName = findViewById(R.id.tilName);
        tilUser = findViewById(R.id.tilUser);
        tilPass = findViewById(R.id.tilPass);
        tilConfirm = findViewById(R.id.tilConfirm);
        etName = findViewById(R.id.etName);
        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        etConfirm = findViewById(R.id.etConfirm);
        pbStrength = findViewById(R.id.pbStrength);
        tvStrength = findViewById(R.id.tvStrength);
        MaterialButton btn = findViewById(R.id.btnRegister);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());

        etPass.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { updateStrength(e.toString()); }
        });

        btn.setOnClickListener(v -> register());
    }

    private void updateStrength(String p) {
        int s = SecurityUtils.passwordStrength(p);
        pbStrength.setProgress(s * 25);
        int color;
        if (s <= 1) color = getColor(R.color.red);
        else if (s == 2) color = getColor(R.color.amber);
        else color = getColor(R.color.green);
        pbStrength.setIndicatorColor(color);
        tvStrength.setTextColor(color);
        tvStrength.setText(p.isEmpty() ? "Password strength" : "Password strength: " + SecurityUtils.strengthLabel(s));
    }

    private String t(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString();
    }

    private void register() {
        String name = t(etName).trim();
        String user = t(etUser).trim();
        String pass = t(etPass);
        String conf = t(etConfirm);

        tilName.setError(null);
        tilUser.setError(null);
        tilPass.setError(null);
        tilConfirm.setError(null);

        if (name.isEmpty()) { tilName.setError("Enter your full name"); return; }
        if (!user.matches("^[A-Za-z0-9_]{4,}$")) {
            tilUser.setError("Min 4 chars: letters, numbers, underscore only");
            return;
        }
        if (pass.length() < 6) { tilPass.setError("Minimum 6 characters"); return; }
        if (!pass.equals(conf)) { tilConfirm.setError("Passwords do not match"); return; }

        boolean ok = db.registerUser(user, name, SecurityUtils.sha256(pass));
        if (ok) {
            db.addLog("SECURE", user, "SUCCESS", "New account registered (prepared INSERT, hashed password)");
            Toast.makeText(this, "Account created securely ✔", Toast.LENGTH_LONG).show();
            finish();
        } else {
            tilUser.setError("Username already exists");
        }
    }
}
