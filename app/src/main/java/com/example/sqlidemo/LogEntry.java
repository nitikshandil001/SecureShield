package com.example.sqlidemo;

public class LogEntry {
    public String time, mode, input, result, detail;

    public LogEntry(String time, String mode, String input, String result, String detail) {
        this.time = time;
        this.mode = mode;
        this.input = input;
        this.result = result;
        this.detail = detail;
    }
}
