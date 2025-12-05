package com.example.noteapp.BUS;

import android.content.ContentResolver;

import com.example.noteapp.DAO.NoteDAO;
import com.example.noteapp.DTO.Note;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoteBUS {

    private final ArrayList<Note> listNote;
    private final NoteDAO noteDAO;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    public NoteBUS(ContentResolver contentResolver) {
        noteDAO = new NoteDAO(contentResolver);
        // LẤY LIST TỪ DAO VÀ BỌC LẠI THÀNH ArrayList
        listNote = new ArrayList<>(noteDAO.getAll());

        Collections.sort(listNote, (note1, note2) -> {
            String d1 = note1.getUpdatedAt();
            String d2 = note2.getUpdatedAt();
            return compareDatesSafe(d2, d1); // mới trước
        });
    }

    // ================= THÙNG RÁC =================

    public List<Note> getTrashNotes() {
        return noteDAO.getTrashNotes();
    }
    public List<Note> getArchivedNotes() {
        return noteDAO.getArchivedNotes();
    }
    public boolean moveToTrash(int id) {
        boolean ok = noteDAO.moveToTrash(id);
        if (ok) {
            Note n = getNoteById(id);
            if (n != null) listNote.remove(n);   // để biến mất khỏi danh sách chính
        }
        return ok;
    }

    public boolean moveToArchive(int id) {
        boolean ok = noteDAO.moveToArchive(id);
        if (ok) {
            Note n = getNoteById(id);
            if (n != null) listNote.remove(n);   // mất khỏi màn chính
        }
        return ok;
    }
    public boolean setArchived(int id, boolean archived) {
        boolean ok = noteDAO.setArchived(id, archived);
        if (ok) {
            // Nếu đang chuyển sang lưu trữ thì bỏ khỏi list ghi chú chính
            if (archived) {
                Note n = getNoteById(id);
                if (n != null) {
                    listNote.remove(n);
                }
            }
            // Nếu sau này bạn làm chức năng bỏ lưu trữ (archived = false)
            // thì có thể thêm logic add lại vào listNote ở đây.
        }
        return ok;
    }

    public boolean deleteForever(int id) {
        return noteDAO.deleteForever(id);
    }


    // =============================================

    private int compareDatesSafe(String s1, String s2) {
        if (s1 == null || s1.trim().isEmpty() ||
                s2 == null || s2.trim().isEmpty()) {
            return 0;
        }
        try {
            Date d1 = dateFormat.parse(s1);
            Date d2 = dateFormat.parse(s2);
            if (d1 == null || d2 == null) return 0;
            return d1.compareTo(d2);
        } catch (ParseException e) {
            return 0;
        }
    }

    public ArrayList<Note> getAll() { return listNote; }

    public Note getNoteById(int id) {
        for (Note n : listNote) {
            if (n.getId() == id) return n;
        }
        return null;
    }

    public int getIndexById(int id) {
        for (int i = 0; i < listNote.size(); i++) {
            if (listNote.get(i).getId() == id) return i;
        }
        return -1;
    }

    public Note insert(Note note) {
        Note newNote = noteDAO.insert(note);
        if (newNote != null) {
            listNote.add(0, newNote);
        }
        return newNote;
    }

    public boolean update(Note note) {
        if (noteDAO.update(note)) {
            int index = getIndexById(note.getId());
            if (index != -1) {
                listNote.set(index, note);
            }
            return true;
        }
        return false;
    }

    // Nếu vẫn muốn dùng delete() cũ để xóa hẳn:
    public boolean delete(int id) {
        if (noteDAO.delete(id)) {
            Note n = getNoteById(id);
            if (n != null) {
                listNote.remove(n);
            }
            return true;
        }
        return false;
    }

    public ArrayList<Note> search(String text) {
        ArrayList<Note> filterList = new ArrayList<>();
        if (text == null) text = "";
        String key = text.toLowerCase();

        for (Note item : listNote) {
            String title = item.getTitle();
            if (title != null && title.toLowerCase().contains(key)) {
                filterList.add(item);
            }
        }
        return filterList;
    }

    public void deleteAll() {
        // nếu cần thì bổ sung sau
    }
}
