package com.example.noteapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "NoteAppDB.db";
    // tăng version để onUpgrade chạy
    public static final int DATABASE_VERSION = 4;

    public static final String TABLE_NOTES = "notes";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NOTES + " (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT," +
                "content TEXT," +
                "created_at TEXT," +
                "updated_at TEXT," +
                "path_image TEXT," +
                "reminder_time TEXT," +
                "is_deleted INTEGER DEFAULT 0," +
                "is_archived INTEGER DEFAULT 0" +
                ")");
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v1 -> v2: thêm is_deleted
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_NOTES +
                    " ADD COLUMN is_deleted INTEGER DEFAULT 0");
        }
        // v2 -> v3: thêm is_archived
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_NOTES +
                    " ADD COLUMN is_archived INTEGER DEFAULT 0");
        }
    }

    public void clearAllNotes() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NOTES, null, null);
    }
}
