package com.example.noteapp.Provider;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.noteapp.DatabaseHelper;

public class MyContentProvider extends ContentProvider {

    public static final String AUTHORITY = "com.demo.note.provider";
    public static final String PATH_NOTES = "notes";

    public static final Uri CONTENT_URI =
            Uri.parse("content://" + AUTHORITY + "/" + PATH_NOTES);

    // Tên cột dùng chung cho DAO / BUS
    public static final String id = "_id";
    public static final String title = "title";
    public static final String content = "content";
    public static final String createdAt = "created_at";
    public static final String updatedAt = "updated_at";
    public static final String pathImage = "path_image";
    public static final String reminderTime = "reminder_time";
    public static final String isDeleted    = "is_deleted";
    public static final String isArchived = "is_archived";

    private static final int NOTES = 1;
    private static final int NOTE_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        uriMatcher.addURI(AUTHORITY, PATH_NOTES, NOTES);
        uriMatcher.addURI(AUTHORITY, PATH_NOTES + "/#", NOTE_ID);
    }

    private DatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context == null) return false;
        dbHelper = new DatabaseHelper(context);
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection,
                        @Nullable String selection, @Nullable String[] selectionArgs,
                        @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        switch (uriMatcher.match(uri)) {
            case NOTES:
                cursor = db.query(DatabaseHelper.TABLE_NOTES,
                        projection, selection, selectionArgs,
                        null, null, sortOrder);
                break;
            case NOTE_ID:
                long id = ContentUris.parseId(uri);
                cursor = db.query(DatabaseHelper.TABLE_NOTES,
                        projection,
                        "_id=?",
                        new String[]{String.valueOf(id)},
                        null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unsupported URI " + uri);
        }

        if (cursor != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case NOTES:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + "." + PATH_NOTES;
            case NOTE_ID:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + "." + PATH_NOTES;
            default:
                throw new IllegalArgumentException("Unsupported URI " + uri);
        }
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (uriMatcher.match(uri) != NOTES) {
            throw new IllegalArgumentException("Invalid URI for insert " + uri);
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long rowId = db.insert(DatabaseHelper.TABLE_NOTES, null, values);
        if (rowId > 0) {
            Uri noteUri = ContentUris.withAppendedId(CONTENT_URI, rowId);
            getContext().getContentResolver().notifyChange(noteUri, null);
            return noteUri;
        }
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, String selection, String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int match = uriMatcher.match(uri);
        int rows;

        switch (match) {
            case NOTES:
                rows = db.delete(DatabaseHelper.TABLE_NOTES, selection, selectionArgs);
                break;
            case NOTE_ID:
                String idStr = uri.getLastPathSegment();
                rows = db.delete(DatabaseHelper.TABLE_NOTES,
                        "_id = ?", new String[]{idStr});
                break;
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }

        if (rows > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rows;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values,
                      @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows;

        switch (uriMatcher.match(uri)) {
            case NOTES:
                rows = db.update(DatabaseHelper.TABLE_NOTES,
                        values, selection, selectionArgs);
                break;
            case NOTE_ID:
                long id = ContentUris.parseId(uri);
                rows = db.update(DatabaseHelper.TABLE_NOTES,
                        values, "_id=?", new String[]{String.valueOf(id)});
                break;
            default:
                throw new IllegalArgumentException("Unsupported URI " + uri);
        }

        if (rows > 0) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rows;
    }
}
