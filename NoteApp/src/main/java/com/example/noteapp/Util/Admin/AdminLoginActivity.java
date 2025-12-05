package com.example.noteapp.Util.Admin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.noteapp.R;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText edtAdminUser, edtAdminPass;
    private Button btnAdminLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        // Nếu đã đăng nhập admin trước đó thì vào thẳng AdminActivity
        SharedPreferences prefs = getSharedPreferences("admin_prefs", MODE_PRIVATE);
        boolean isLogged = prefs.getBoolean("is_admin_logged_in", false);
        if (isLogged) {
            startActivity(new Intent(this, AdminActivity.class));
            finish();
            return;
        }

        edtAdminUser = findViewById(R.id.edtAdminUser);
        edtAdminPass = findViewById(R.id.edtAdminPass);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);

        btnAdminLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String user = edtAdminUser.getText().toString().trim();
        String pass = edtAdminPass.getText().toString().trim();

        // Tài khoản admin cố định phục vụ demo
        // Có thể đổi tùy ý: ví dụ admin / 123456
        if ("admin".equals(user) && "123456".equals(pass)) {
            SharedPreferences prefs = getSharedPreferences("admin_prefs", MODE_PRIVATE);
            prefs.edit()
                    .putBoolean("is_admin_logged_in", true)
                    .apply();

            startActivity(new Intent(this, AdminActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Sai tài khoản hoặc mật khẩu admin", Toast.LENGTH_SHORT).show();
        }
    }
}
