package com.example.tms.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class TmsDbHelper extends SQLiteOpenHelper {
    public TmsDbHelper(Context context) {
        super(context, "tms_local.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (user_id TEXT PRIMARY KEY, full_name TEXT, email TEXT, role TEXT);");
        db.execSQL("CREATE TABLE vehicles (vehicle_id TEXT PRIMARY KEY, registration_no TEXT, vehicle_type TEXT, status TEXT);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS vehicles");
        onCreate(db);
    }
}
