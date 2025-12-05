package com.example.noteapp.GUI;

import com.example.noteapp.Util.ApiConfig;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.example.noteapp.R;

import org.json.JSONObject;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin, btnRegister;
    private ImageButton btnBack;
/*
    private static final String LOGIN_URL = "http://10.0.2.2/login.php";*/

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(LoginActivity.this,
                        "Nhập đầy đủ email và mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            new LoginTask(email, password).execute();
        });
    }

    private class LoginTask extends AsyncTask<Void, Void, JSONObject> {

        private final String email;
        private final String password;
        private String errorMessage;

        LoginTask(String email, String password) {
            this.email = email;
            this.password = password;
        }

        @Override
        protected JSONObject doInBackground(Void... voids) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(ApiConfig.LOGIN_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setDoInput(true);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

                JSONObject body = new JSONObject();
                body.put("email", email);
                body.put("password", password);

                OutputStream os = new BufferedOutputStream(conn.getOutputStream());
                os.write(body.toString().getBytes("UTF-8"));
                os.flush();
                os.close();

                int code = conn.getResponseCode();
                BufferedReader br = new BufferedReader(new InputStreamReader(
                        code >= 400 ? conn.getErrorStream() : conn.getInputStream()
                ));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                if (code != 200) {
                    errorMessage = "HTTP " + code;
                    return null;
                }

                return new JSONObject(sb.toString());

            } catch (Exception e) {
                errorMessage = e.getMessage();
                return null;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }

        @Override
        protected void onPostExecute(JSONObject res) {
            if (res == null) {
                Toast.makeText(LoginActivity.this,
                        "Đăng nhập lỗi: " + errorMessage, Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = res.optBoolean("success", false);
            if (!success) {
                String msg = res.optString("message", "Sai email hoặc mật khẩu");
                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                return;
            }

            // ĐOẠN BẠN ĐANG HỎI – đặt ở đây
            int userId    = res.optInt("user_id", -1);
            String name   = res.optString("full_name", "");
            String emailR = res.optString("email", "");
            String token  = res.optString("token", "");

            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            prefs.edit()
                    .putInt("user_id", userId)
                    .putString("full_name", name)
                    .putString("email", emailR)
                /*    .putString("token", token)*/
                    .apply();

            Toast.makeText(LoginActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }
}


