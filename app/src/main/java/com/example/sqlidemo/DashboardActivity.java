package com.example.sqlidemo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DashboardActivity extends AppCompatActivity {

    DBHelper db;
    TextView tvUsers, tvBlocked, tvBreach;
    String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = new DBHelper(this);

        String username = getIntent().getStringExtra("username");
        String fullName = getIntent().getStringExtra("fullName");
        role = getIntent().getStringExtra("role");
        String mode = getIntent().getStringExtra("mode");
        if (fullName == null || fullName.isEmpty()) fullName = username == null ? "User" : username;

        ((TextView) findViewById(R.id.tvAvatar)).setText(fullName.substring(0, 1).toUpperCase());
        ((TextView) findViewById(R.id.tvName)).setText(fullName);
        ((TextView) findViewById(R.id.tvRole)).setText(role);
        ((TextView) findViewById(R.id.tvMode)).setText("Session: " + mode + " mode");

        tvUsers = findViewById(R.id.tvUsers);
        tvBlocked = findViewById(R.id.tvBlocked);
        tvBreach = findViewById(R.id.tvBreach);

        findViewById(R.id.cardLab).setOnClickListener(v ->
                startActivity(new Intent(this, AttackLabActivity.class)));

        findViewById(R.id.cardLogs).setOnClickListener(v ->
                startActivity(new Intent(this, LogsActivity.class)));

        findViewById(R.id.cardUsers).setOnClickListener(v -> {
            if (!"Administrator".equals(role)) {
                Toast.makeText(this, "🔒 Administrator access only", Toast.LENGTH_SHORT).show();
                return;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle("User Database (hashed)")
                    .setMessage(db.getUsersSummary() +
                            "\n\nPasswords are never stored in plain text. Only SHA-256 hashes are saved.")
                    .setPositiveButton("Close", null)
                    .show();
        });

        findViewById(R.id.cardAbout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("How prevention works")
                        .setMessage("VULNERABLE:\nUser input is joined into the SQL text, so input like ' OR '1'='1 changes the query logic.\n\n"
                                + "SECURE:\nThe SQL structure is sent first with ? placeholders. User input is bound afterwards purely as data and can never become SQL code.\n\n"
                                + "EXTRA LAYERS:\n• SHA-256 password hashing\n• Input validation\n• Attack detection & logging")
                        .setPositiveButton("Got it", null)
                        .show());

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvUsers.setText(String.valueOf(db.countUsers()));
        tvBlocked.setText(String.valueOf(db.countLogs("ATTACK BLOCKED")));
        tvBreach.setText(String.valueOf(db.countLogs("BREACH")));
    }
}
