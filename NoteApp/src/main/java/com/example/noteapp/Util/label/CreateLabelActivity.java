package com.example.noteapp.Util.label;


import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.R;
import com.example.noteapp.Util.LabelManager;

public class CreateLabelActivity extends AppCompatActivity {

    private EditText edtLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_label);

        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvTitle  = findViewById(R.id.tvTitle);
        tvTitle.setText("Tạo nhãn mới");

        edtLabel = findViewById(R.id.edtLabelName);
        Button btnSave = findViewById(R.id.btnSaveLabel);

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String name = edtLabel.getText().toString().trim();
            if (!name.isEmpty()) {
                LabelManager.addLabel(this, name);
                finish();
            }
        });
    }
}

