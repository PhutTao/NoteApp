package com.example.noteapp.Util.label;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.R;
import com.example.noteapp.Util.LabelManager;

import java.util.List;

public class ManageLabelsActivity extends AppCompatActivity {

    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_labels);

        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvTitle  = findViewById(R.id.tvTitle);
        tvTitle.setText("Quản lý nhãn");

        ListView listView = findViewById(R.id.listLabels);

        List<String> labels = LabelManager.getLabels(this);
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, labels);
        listView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            String label = adapter.getItem(position);
            if (label != null) {
                LabelManager.removeLabel(this, label);
                adapter.remove(label);
            }
            return true;
        });
    }
}
