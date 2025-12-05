package com.example.noteapp.Util.more;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.noteapp.BUS.NoteBUS;
import com.example.noteapp.DTO.Note;
import com.example.noteapp.GUI.NoteAdapter;
import com.example.noteapp.R;

import java.util.List;

public class ArchiveActivity extends AppCompatActivity {

    private RecyclerView rcvArchive;
    private TextView tvEmptyArchive;
    private NoteBUS noteBUS;
    private NoteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_archive);

        // toolbar chung
        View toolbar = findViewById(R.id.toolbar);
        ImageView btnBack = toolbar.findViewById(R.id.btnBack);
        TextView tvTitle  = toolbar.findViewById(R.id.tvTitle);
        tvTitle.setText("Lưu trữ");
        btnBack.setOnClickListener(v -> onBackPressed());

        rcvArchive     = findViewById(R.id.rcvArchiveNotes);
        tvEmptyArchive = findViewById(R.id.tvEmptyArchive);

        noteBUS = new NoteBUS(getContentResolver());

        List<Note> archived = noteBUS.getArchivedNotes();  // đã viết trong NoteBUS

        rcvArchive.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(this, archived, noteBUS); // dùng lại adapter hiện có
        rcvArchive.setAdapter(adapter);

        if (archived.isEmpty()) {
            tvEmptyArchive.setVisibility(View.VISIBLE);
        } else {
            tvEmptyArchive.setVisibility(View.GONE);
        }
    }
}
