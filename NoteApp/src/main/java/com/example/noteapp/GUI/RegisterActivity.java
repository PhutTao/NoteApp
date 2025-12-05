package com.example.noteapp.GUI;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.example.noteapp.R;
import com.example.noteapp.Util.ApiClient;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtFullName, edtEmailRegister, edtPasswordRegister;
    private Button btnCreateAccount, btnRegisterGoogle;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Ánh xạ view
        edtFullName         = findViewById(R.id.edtFullName);
        edtEmailRegister    = findViewById(R.id.edtEmailRegister);
        edtPasswordRegister = findViewById(R.id.edtPasswordRegister);
        btnCreateAccount    = findViewById(R.id.btnCreateAccount);
        btnRegisterGoogle   = findViewById(R.id.btnRegisterGoogle);
        btnBack             = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        // Đăng ký tài khoản thường
        btnCreateAccount.setOnClickListener(view -> {
            String fullName = edtFullName.getText().toString().trim();
            String email    = edtEmailRegister.getText().toString().trim();
            String password = edtPasswordRegister.getText().toString().trim();

            // Kiểm tra cơ bản
            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(RegisterActivity.this,
                        "Nhập đầy đủ họ tên, email, mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(RegisterActivity.this,
                        "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.length() < 6) {
                Toast.makeText(RegisterActivity.this,
                        "Mật khẩu phải ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                return;
            }

            // Khoá nút tránh bấm nhiều lần
            btnCreateAccount.setEnabled(false);

            ApiClient.register(fullName, email, password, new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> {
                        btnCreateAccount.setEnabled(true);
                        Toast.makeText(RegisterActivity.this,
                                "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    String resp = response.body() != null ? response.body().string() : "";

                    try {
                        if (!response.isSuccessful()) {
                            // HTTP khác 200 vẫn cố gắng parse message nếu có
                            JSONObject err = resp.isEmpty() ? null : new JSONObject(resp);
                            String msg = err != null
                                    ? err.optString("message", "Lỗi HTTP " + response.code())
                                    : "Lỗi HTTP " + response.code();

                            runOnUiThread(() -> {
                                btnCreateAccount.setEnabled(true);
                                Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }

                        JSONObject obj = new JSONObject(resp);
                        boolean success = obj.optBoolean("success", false);
                        final String message = obj.optString(
                                "message",
                                success ? "Đăng ký thành công" : "Đăng ký thất bại"
                        );

                        runOnUiThread(() -> {
                            btnCreateAccount.setEnabled(true);
                            Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
                            if (success) {
                                // Đăng ký xong quay lại màn hình đăng nhập
                                finish();
                            }
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            btnCreateAccount.setEnabled(true);
                            Toast.makeText(RegisterActivity.this,
                                    "Lỗi xử lý dữ liệu", Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
        });

        // Đăng ký bằng Google – tạm thời chưa làm
        btnRegisterGoogle.setOnClickListener(v ->
                Toast.makeText(RegisterActivity.this,
                        "Chức năng Google Sign-In sẽ thêm sau", Toast.LENGTH_SHORT).show());
    }
}
