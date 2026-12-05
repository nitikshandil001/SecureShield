package com.example.sqlidemo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.VH> {

    private List<LogEntry> data = new ArrayList<>();

    public void setData(List<LogEntry> d) {
        data = d;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        LogEntry e = data.get(position);
        h.tvResult.setText(e.result);
        h.tvTime.setText(e.time);
        h.tvInput.setText("Input: " + e.input);
        h.tvDetail.setText(e.detail);
        h.tvMode.setText("Mode: " + e.mode);

        int bg;
        switch (e.result) {
            case "BREACH":         bg = R.drawable.bg_round_red;   break;
            case "ATTACK BLOCKED": bg = R.drawable.bg_round_green; break;
            case "SQL ERROR":      bg = R.drawable.bg_round_amber; break;
            case "SUCCESS":        bg = R.drawable.bg_round_blue;  break;
            default:               bg = R.drawable.bg_round_grey;  break;
        }
        h.tvResult.setBackgroundResource(bg);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvResult, tvTime, tvInput, tvDetail, tvMode;

        VH(View v) {
            super(v);
            tvResult = v.findViewById(R.id.tvResult);
            tvTime = v.findViewById(R.id.tvTime);
            tvInput = v.findViewById(R.id.tvInput);
            tvDetail = v.findViewById(R.id.tvDetail);
            tvMode = v.findViewById(R.id.tvMode);
        }
    }
}
