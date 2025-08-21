package com.example.db;

import android.content.Context;
import android.content.res.AssetManager;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class AssetDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "live_tv_assets.db";
    private static final int DATABASE_VERSION = 1;
    private final Context context;

    public AssetDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        executeSqlScript(db, "sql/schema.sql");
        executeSqlScript(db, "sql/seed.sql");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle migrations if schema changes in the future
    }

    private void executeSqlScript(SQLiteDatabase db, String assetPath) {
        AssetManager am = context.getAssets();
        try (InputStream is = am.open(assetPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder statement = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue;
                }
                statement.append(line).append('\n');
                if (trimmed.endsWith(";")) {
                    String sql = statement.toString();
                    db.execSQL(sql);
                    statement.setLength(0);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to execute SQL from assets: " + assetPath, e);
        }
    }
}

