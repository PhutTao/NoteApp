package com.example.noteapp.Util.more;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.noteapp.BUS.NoteBUS;
import com.example.noteapp.DTO.Note;
import com.example.noteapp.GUI.TrashAdapter;
import com.example.noteapp.R;

import java.util.ArrayList;
import java.util.List;

public class TrashActivity extends AppCompatActivity {
    // DANH SÁCH DÙNG CHUNG
    private List<Note> trashList = new ArrayList<>();
    private RecyclerView rcvTrashNotes;
    private TextView tvEmptyTrash;

    private NoteBUS noteBUS;
    private TrashAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trash);

        View toolbar = findViewById(R.id.toolbar);
        ImageView btnBack = toolbar.findViewById(R.id.btnBack);
        TextView tvTitle  = toolbar.findViewById(R.id.tvTitle);
        tvTitle.setText("Thùng rác");
        btnBack.setOnClickListener(v -> onBackPressed());

        rcvTrashNotes = findViewById(R.id.rcvTrashNotes);
        tvEmptyTrash  = findViewById(R.id.tvEmptyTrash);

        noteBUS = new NoteBUS(getContentResolver());

        trashList = noteBUS.getTrashNotes();
        rcvTrashNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TrashAdapter(this, trashList, noteBUS, this::checkEmpty);
        rcvTrashNotes.setAdapter(adapter);

        checkEmpty();
    }

    // XÓA VĨNH VIỄN 1 NOTE TRONG THÙNG RÁC
    private void onDeleteInTrash(Note note, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa vĩnh viễn")
                .setMessage("Ghi chú sẽ bị xóa vĩnh viễn, không thể khôi phục.")
                .setNegativeButton("HỦY", null)
                .setPositiveButton("XÓA", (d, w) -> {
                    boolean ok = noteBUS.deleteForever(note.getId());
                    if (ok) {
                        // dùng field trashList
                        trashList.remove(position);
                        adapter.notifyItemRemoved(position);
                        if (trashList.isEmpty()) {
                            tvEmptyTrash.setVisibility(View.VISIBLE);
                        }
                        Toast.makeText(this, "Đã xóa vĩnh viễn", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Không thể xóa", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void setupRecyclerView() {
        // GÁN VÀO FIELD, KHÔNG TẠO BIẾN CỤC BỘ MỚI
        trashList = noteBUS.getTrashNotes();

        rcvTrashNotes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TrashAdapter(this, trashList, noteBUS, this::checkEmpty);
        rcvTrashNotes.setAdapter(adapter);

        checkEmpty();
    }

    private void checkEmpty() {
        if (adapter == null || adapter.getItemCount() == 0) {
            tvEmptyTrash.setVisibility(View.VISIBLE);
        } else {
            tvEmptyTrash.setVisibility(View.GONE);
        }
    }
}