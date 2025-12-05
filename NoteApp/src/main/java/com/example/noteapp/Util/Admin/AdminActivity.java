package com.example.noteapp.Util.Admin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.R;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        // kiểm tra đã đăng nhập admin chưa
        SharedPreferences prefs = getSharedPreferences("admin_prefs", MODE_PRIVATE);
        boolean isLogged = prefs.getBoolean("is_admin_logged_in", false);
        if (!isLogged) {
            startActivity(new Intent(this, AdminLoginActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_admin);
        // Toolbar chung
        View toolbar   = findViewById(R.id.toolbar);
        ImageView btnBack = toolbar.findViewById(R.id.btnBack);
        TextView tvTitle  = toolbar.findViewById(R.id.tvTitle);

        tvTitle.setText("Màn hình Admin");
        btnBack.setOnClickListener(v -> onBackPressed());

        // Các mục chức năng trong Admin
        LinearLayout btnManageUsers  = findViewById(R.id.btnManageUsers);
        LinearLayout btnManageNotes  = findViewById(R.id.btnManageNotes);
        LinearLayout btnBackupSync   = findViewById(R.id.btnBackupSync);
        LinearLayout btnSystemLog    = findViewById(R.id.btnSystemLog);

        btnManageUsers.setOnClickListener(v ->
                Toast.makeText(this, "Mô phỏng: Quản lý người dùng", Toast.LENGTH_SHORT).show()
        );

        btnManageNotes.setOnClickListener(v ->
                Toast.makeText(this, "Mô phỏng: Quản lý ghi chú", Toast.LENGTH_SHORT).show()
        );

        btnBackupSync.setOnClickListener(v ->
                Toast.makeText(this, "Mô phỏng: Sao lưu & đồng bộ", Toast.LENGTH_SHORT).show()
        );

        btnSystemLog.setOnClickListener(v ->
                Toast.makeText(this, "Mô phỏng: Nhật ký hệ thống", Toast.LENGTH_SHORT).show()
        );
    }
}
