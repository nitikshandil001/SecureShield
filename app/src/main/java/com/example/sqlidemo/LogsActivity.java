package com.example.sqlidemo;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class LogsActivity extends AppCompatActivity {

    DBHelper db;
    LogAdapter adapter;
    TextView tvEmpty, tvSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logs);

        db = new DBHelper(this);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvSummary = findViewById(R.id.tvSummary);

        RecyclerView rv = findViewById(R.id.rvLogs);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LogAdapter();
        rv.setAdapter(adapter);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnClear).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Clear all logs?")
                        .setMessage("This cannot be undone.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Clear", (d, w) -> { db.clearLogs(); load(); })
                        .show());
        load();
    }

    private void load() {
        List<LogEntry> list = db.getLogs();
        adapter.setData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        tvSummary.setText(list.size() + " security events recorded");
    }
}
