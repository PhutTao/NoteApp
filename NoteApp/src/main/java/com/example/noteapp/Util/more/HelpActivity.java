package com.example.noteapp.Util.more;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.R;

public class HelpActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_help);

        // cấu hình toolbar chung
        View toolbar = findViewById(R.id.toolbar);
        ImageView btnBack = toolbar.findViewById(R.id.btnBack);
        TextView tvTitle  = toolbar.findViewById(R.id.tvTitle);

        tvTitle.setText("Trợ giúp");
        btnBack.setOnClickListener(v -> onBackPressed());
    }
}
