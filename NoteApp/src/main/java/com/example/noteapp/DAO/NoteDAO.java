package com.example.noteapp.DAO;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

import com.example.noteapp.DTO.Note;
import com.example.noteapp.Provider.MyContentProvider;

import java.util.ArrayList;
import java.util.List;

public class NoteDAO {

    private final ContentResolver contentResolver;

    // tên cột soft delete trong DB
    private static final String COL_IS_DELETED = "is_deleted";

    public NoteDAO(ContentResolver contentResolver) {
        this.contentResolver = contentResolver;
    }

    public Note insert(Note note) {
        ContentValues values = new ContentValues();
        values.put(MyContentProvider.title,        note.getTitle());
        values.put(MyContentProvider.content,      note.getContent());
        values.put(MyContentProvider.createdAt,    note.getCreatedAt());
        values.put(MyContentProvider.updatedAt,    note.getUpdatedAt());
        values.put(MyContentProvider.pathImage,    note.getPathImage());
        values.put(MyContentProvider.reminderTime, note.getReminderTime());
        values.put(MyContentProvider.isDeleted, 0);
        // mặc định ghi chú mới không nằm trong thùng rác
        values.put(COL_IS_DELETED, 0);

        Uri uri = contentResolver.insert(MyContentProvider.CONTENT_URI, values);
        if (uri == null) return null;

        Cursor cursor = contentResolver.query(uri, null, null, null, null);
        Note newNote = null;
        if (cursor != null && cursor.moveToFirst()) {
            newNote = cursorToNote(cursor);
            cursor.close();
        }
        return newNote;
    }

    public boolean update(Note note) {
        ContentValues values = new ContentValues();
        values.put(MyContentProvider.title,        note.getTitle());
        values.put(MyContentProvider.content,      note.getContent());
        values.put(MyContentProvider.updatedAt,    note.getUpdatedAt());
        values.put(MyContentProvider.pathImage,    note.getPathImage());
        values.put(MyContentProvider.reminderTime, note.getReminderTime());

        Uri updateUri = Uri.parse(MyContentProvider.CONTENT_URI + "/" + note.getId());
        int rows = contentResolver.update(
                updateUri,
                values,
                MyContentProvider.id + "=?",
                new String[]{String.valueOf(note.getId())}
        );
        return rows > 0;
    }

    // xóa cứng (nếu còn dùng ở đâu đó)
    public boolean delete(int id) {
        Uri uri = Uri.parse(MyContentProvider.CONTENT_URI + "/" + id);
        int rows = contentResolver.delete(
                uri,
                MyContentProvider.id + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    // ====== PHẦN THÙNG RÁC ======

    // Lấy danh sách ghi chú bình thường (không xóa, không lưu trữ)
    public List<Note> getAll() {
        List<Note> list = new ArrayList<>();

        Cursor c = contentResolver.query(
                MyContentProvider.CONTENT_URI,
                null,
                MyContentProvider.isDeleted + " = 0 AND " + MyContentProvider.isArchived + " = 0",
                null,
                MyContentProvider.updatedAt + " DESC"
        );

        if (c != null) {
            while (c.moveToNext()) {
                list.add(cursorToNote(c));
            }
            c.close();
        }
        return list;
    }

    // Ghi chú trong thùng rác
    public List<Note> getTrashNotes() {
        List<Note> list = new ArrayList<>();

        Cursor c = contentResolver.query(
                MyContentProvider.CONTENT_URI,
                null,
                MyContentProvider.isDeleted + " = 1",
                null,
                MyContentProvider.updatedAt + " DESC"
        );

        if (c != null) {
            while (c.moveToNext()) {
                list.add(cursorToNote(c));
            }
            c.close();
        }
        return list;
    }

    // Đưa vào thùng rác (soft delete)
    public boolean moveToTrash(int id) {
        ContentValues cv = new ContentValues();
        cv.put(MyContentProvider.isDeleted, 1);

        Uri uri = Uri.withAppendedPath(MyContentProvider.CONTENT_URI, String.valueOf(id));
        int rows = contentResolver.update(
                uri,
                cv,
                MyContentProvider.id + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    // Xóa vĩnh viễn
    public boolean deleteForever(int id) {
        Uri uri = Uri.withAppendedPath(MyContentProvider.CONTENT_URI, String.valueOf(id));
        int rows = contentResolver.delete(
                uri,
                MyContentProvider.id + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    // Ghi chú đã Lưu trữ
    public List<Note> getArchivedNotes() {
        List<Note> list = new ArrayList<>();

        String selection = MyContentProvider.isArchived + "=? AND " +
                MyContentProvider.isDeleted + "=?";
        String[] args = new String[]{"1", "0"};
        String orderBy = MyContentProvider.updatedAt + " DESC";

        Cursor c = contentResolver.query(
                MyContentProvider.CONTENT_URI,
                null,
                selection,
                args,
                orderBy
        );

        if (c != null) {
            while (c.moveToNext()) {
                list.add(cursorToNote(c));
            }
            c.close();
        }
        return list;
    }

    // Đánh dấu Lưu trữ
    public boolean moveToArchive(int id) {
        ContentValues cv = new ContentValues();
        cv.put(MyContentProvider.isArchived, 1);

        Uri uri = Uri.parse(MyContentProvider.CONTENT_URI + "/" + id);

        int rows = contentResolver.update(
                uri,
                cv,
                MyContentProvider.id + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    public boolean setArchived(int id, boolean archived) {
        ContentValues cv = new ContentValues();
        cv.put("is_archived", archived ? 1 : 0);

        Uri uri = Uri.parse(MyContentProvider.CONTENT_URI + "/" + id);
        int rows = contentResolver.update(
                uri,
                cv,
                MyContentProvider.id + "=?",
                new String[]{String.valueOf(id)}
        );
        return rows > 0;
    }

    // map Cursor -> Note dùng ContentProvider
    private Note cursorToNote(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(MyContentProvider.id));
        String title        = cursor.getString(cursor.getColumnIndexOrThrow(MyContentProvider.title));
        String content      = cursor.getString(cursor.getColumnIndexOrThrow(MyContentProvider.content));
        String createdAt    = cursor.getString(cursor.getColumnIndexOrThrow(MyContentProvider.createdAt));
        String updatedAt    = cursor.getString(cursor.getColumnIndexOrThrow(MyContentProvider.updatedAt));
        String pathImage    = cursor.getString(cursor.getColumnIndexOrThrow(MyContentProvider.pathImage));
        String reminderTime = cursor.getString(cursor.getColumnIndexOrThrow(MyContentProvider.reminderTime));
        return new Note(id, title, content, createdAt, updatedAt, pathImage, reminderTime);
    }
}
