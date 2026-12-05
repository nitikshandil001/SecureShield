package com.example.sqlidemo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "secureshield.db";
    private static final int DB_VERSION = 1;

    /** SECURE query: structure is fixed, values are supplied separately (prepared / bind arguments) */
    public static final String SECURE_QUERY =
            "SELECT id, username, full_name, role FROM users WHERE username = ? AND password_hash = ?";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL UNIQUE, " +
                "full_name TEXT NOT NULL, " +
                "password_hash TEXT NOT NULL, " +
                "role TEXT NOT NULL)");
        db.execSQL("CREATE TABLE logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "time TEXT NOT NULL, " +
                "mode TEXT NOT NULL, " +
                "input TEXT, " +
                "result TEXT NOT NULL, " +
                "detail TEXT)");

        seed(db, "admin", "System Administrator", "admin123", "Administrator");
        seed(db, "rahul", "Rahul Sharma", "rahul@123", "Student");
        seed(db, "priya", "Priya Singh", "priya@123", "Student");
    }

    private void seed(SQLiteDatabase db, String user, String name, String plainPw, String role) {
        ContentValues cv = new ContentValues();
        cv.put("username", user);
        cv.put("full_name", name);
        cv.put("password_hash", SecurityUtils.sha256(plainPw));
        cv.put("role", role);
        db.insert("users", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS logs");
        onCreate(db);
    }


    //  VULNERABLE LOGIN - user input is concatenated into the SQL string

    public static String buildVulnerableQuery(String username, String passwordHash) {
        return "SELECT id, username, full_name, role FROM users WHERE username='" + username
                + "' AND password_hash='" + passwordHash + "'";
    }

    public User loginVulnerable(String username, String passwordHash) {
        Cursor c = getReadableDatabase().rawQuery(buildVulnerableQuery(username, passwordHash), null);
        return readUser(c);
    }


    //  SECURE LOGIN - prepared statement style (bind arguments)

    public User loginSecure(String username, String passwordHash) {
        Cursor c = getReadableDatabase().rawQuery(SECURE_QUERY, new String[]{username, passwordHash});
        return readUser(c);
    }

    private User readUser(Cursor c) {
        try {
            if (c != null && c.moveToFirst()) {
                return new User(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("username")),
                        c.getString(c.getColumnIndexOrThrow("full_name")),
                        c.getString(c.getColumnIndexOrThrow("role")));
            }
            return null;
        } finally {
            if (c != null) c.close();
        }
    }

    
    //  SECURE REGISTRATION - SQLiteStatement with bound parameters

    public boolean usernameExists(String username) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM users WHERE username = ?", new String[]{username});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    public boolean registerUser(String username, String fullName, String passwordHash) {
        if (usernameExists(username)) return false;
        try {
            SQLiteStatement st = getWritableDatabase().compileStatement(
                    "INSERT INTO users(username, full_name, password_hash, role) VALUES (?, ?, ?, 'Student')");
            st.bindString(1, username);
            st.bindString(2, fullName);
            st.bindString(3, passwordHash);
            long id = st.executeInsert();
            st.close();
            return id != -1;
        } catch (Exception e) {
            return false;
        }
    }

    // =====================================================================
    //  SECURITY LOGS
    // =====================================================================
    public void addLog(String mode, String input, String result, String detail) {
        ContentValues cv = new ContentValues();
        cv.put("time", new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault()).format(new Date()));
        cv.put("mode", mode);
        cv.put("input", input);
        cv.put("result", result);
        cv.put("detail", detail);
        getWritableDatabase().insert("logs", null, cv);
    }

    public List<LogEntry> getLogs() {
        List<LogEntry> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT time, mode, input, result, detail FROM logs ORDER BY id DESC LIMIT 100", null);
        while (c.moveToNext()) {
            list.add(new LogEntry(c.getString(0), c.getString(1), c.getString(2),
                    c.getString(3), c.getString(4)));
        }
        c.close();
        return list;
    }

    public void clearLogs() {
        getWritableDatabase().execSQL("DELETE FROM logs");
    }

    // =====================================================================
    //  STATISTICS / ADMIN VIEW
    // =====================================================================
    public int countUsers() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM users", null);
        c.moveToFirst();
        int n = c.getInt(0);
        c.close();
        return n;
    }

    public int countLogs(String result) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM logs WHERE result = ?", new String[]{result});
        c.moveToFirst();
        int n = c.getInt(0);
        c.close();
        return n;
    }

    public String getUsersSummary() {
        StringBuilder sb = new StringBuilder();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT username, role, password_hash FROM users ORDER BY id", null);
        while (c.moveToNext()) {
            String h = c.getString(2);
            sb.append("👤 ").append(c.getString(0)).append("  (").append(c.getString(1)).append(")\n")
              .append("🔒 ").append(h, 0, 24).append("...\n\n");
        }
        c.close();
        return sb.toString().trim();
    }
}
