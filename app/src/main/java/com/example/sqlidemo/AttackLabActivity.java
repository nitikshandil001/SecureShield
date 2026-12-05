package com.example.sqlidemo;

import android.os.Bundle;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AttackLabActivity extends AppCompatActivity {

    private static final String[] PAYLOADS = {
            "admin' OR '1'='1",
            "admin'--",
            "' OR 1=1--",
            "admin'",
            "x'; DROP TABLE users;--"
    };

    TextInputLayout tilUser;
    TextInputEditText etUser, etPass;
    View layoutResults;
    ScrollView scroll;
    TextView tvVulnQuery, tvVulnResult, tvSecQuery, tvSecResult, tvExplain;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attack_lab);

        db = new DBHelper(this);
        tilUser = findViewById(R.id.tilUser);
        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        layoutResults = findViewById(R.id.layoutResults);
        scroll = findViewById(R.id.scroll);
        tvVulnQuery = findViewById(R.id.tvVulnQuery);
        tvVulnResult = findViewById(R.id.tvVulnResult);
        tvSecQuery = findViewById(R.id.tvSecQuery);
        tvSecResult = findViewById(R.id.tvSecResult);
        tvExplain = findViewById(R.id.tvExplain);
        MaterialButton btnRun = findViewById(R.id.btnRun);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());

        // Quick payload chips
        ChipGroup group = findViewById(R.id.chipGroup);
        for (String payload : PAYLOADS) {
            Chip chip = new Chip(this);
            chip.setText(payload);
            chip.setOnClickListener(v -> {
                etUser.setText(payload);
                etPass.setText("anything");
            });
            group.addView(chip);
        }

        btnRun.setOnClickListener(v -> runAttack());
    }

    private void runAttack() {
        String u = etUser.getText() == null ? "" : etUser.getText().toString();
        String p = etPass.getText() == null ? "" : etPass.getText().toString();
        tilUser.setError(null);
        if (u.isEmpty()) { tilUser.setError("Enter a username or pick a payload"); return; }

        String hash = SecurityUtils.sha256(p);
        boolean injected = SecurityUtils.looksLikeInjection(u);

        layoutResults.setVisibility(View.VISIBLE);

        // ---------------- VULNERABLE ----------------
        tvVulnQuery.setText(DBHelper.buildVulnerableQuery(u, "<SHA-256 of password>"));
        try {
            User user = db.loginVulnerable(u, hash);
            if (user != null && injected) {
                setResult(tvVulnResult, "⚠ BREACH\nAuthentication bypassed. Attacker logged in as "
                        + user.username + " (" + user.role + ")", R.color.red);
                db.addLog("VULNERABLE", u, "BREACH", "Attack Lab: bypassed login as " + user.username);
            } else if (user != null) {
                setResult(tvVulnResult, "✔ Legitimate login as " + user.username, R.color.green);
                db.addLog("VULNERABLE", u, "SUCCESS", "Attack Lab: normal login");
            } else {
                setResult(tvVulnResult, "Login failed. No matching user.", R.color.text_grey);
                db.addLog("VULNERABLE", u, "FAILED", "Attack Lab: no match");
            }
        } catch (Exception e) {
            setResult(tvVulnResult, "💥 SQL ERROR\n" + e.getMessage()
                    + "\n\nError messages leak database details to attackers.", R.color.amber);
            db.addLog("VULNERABLE", u, "SQL ERROR", String.valueOf(e.getMessage()));
        }

        // ---------------- SECURE ----------------
        tvSecQuery.setText(DBHelper.SECURE_QUERY + "\n\nbind[1] = '" + u + "'\nbind[2] = <SHA-256 of password>");
        try {
            User user = db.loginSecure(u, hash);
            if (user != null) {
                setResult(tvSecResult, "✔ Legitimate login as " + user.username, R.color.green);
                db.addLog("SECURE", u, "SUCCESS", "Attack Lab: normal login");
            } else if (injected) {
                setResult(tvSecResult, "🛡 ATTACK BLOCKED\nThe input was treated as a plain text value. No rows matched.", R.color.green);
                db.addLog("SECURE", u, "ATTACK BLOCKED", "Attack Lab: payload neutralised by bind arguments");
            } else {
                setResult(tvSecResult, "Login failed. Invalid credentials.", R.color.text_grey);
                db.addLog("SECURE", u, "FAILED", "Attack Lab: invalid credentials");
            }
        } catch (Exception e) {
            setResult(tvSecResult, "Error: " + e.getMessage(), R.color.amber);
        }

        tvExplain.setText(injected
                ? "The quote (') in the payload closes the string in the vulnerable query, so everything after it is executed as SQL.\n\n"
                  + "In the secure query the SQL is compiled first with ? placeholders and your input is bound afterwards as data, so it can never change the query."
                : "No injection pattern detected. Both versions behave the same for normal input. Try a payload chip above to see the difference.");

        scroll.post(() -> scroll.smoothScrollTo(0, layoutResults.getTop()));
    }

    private void setResult(TextView tv, String text, int colorRes) {
        tv.setText(text);
        tv.setTextColor(getColor(colorRes));
    }
}
