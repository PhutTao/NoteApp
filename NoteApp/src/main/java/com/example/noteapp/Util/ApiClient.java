package com.example.noteapp.Util;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApiClient {

    private static final String BASE_URL = "http://localhost:8000/";
    private static final MediaType JSON
            = MediaType.parse("application/json; charset=utf-8");

    private static final OkHttpClient client = new OkHttpClient();


    // ================== REGISTER ==================
    public static void register(String fullName,
                                String email,
                                String password,
                                Callback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("full_name", fullName);
            json.put("email", email);
            json.put("password", password);

            RequestBody body = RequestBody.create(json.toString(), JSON);

            Request request = new Request.Builder()
                    .url(ApiConfig.REGISTER_URL)      // <== dùng ApiConfig
                    .post(body)
                    .build();

            Call call = client.newCall(request);
            call.enqueue(callback);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void login(String email, String password, Callback cb) {
        try {
            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", password);

            RequestBody body = RequestBody.create(json.toString(), JSON);

            Request request = new Request.Builder()
                    .url(BASE_URL + "login.php")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(cb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loginGoogle(String fullName, String email, String googleId, Callback cb) {
        try {
            JSONObject json = new JSONObject();
            json.put("full_name", fullName);
            json.put("email", email);
            json.put("google_id", googleId);

            RequestBody body = RequestBody.create(json.toString(), JSON);

            Request request = new Request.Builder()
                    .url(BASE_URL + "login_google.php")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(cb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveNote(
            int userId,
            int noteId,         // 0 = tạo mới, >0 = update
            String title,
            String content,
            boolean isBold,
            String color,
            String reminderAt,
            Callback cb
    ) {
        try {
            JSONObject json = new JSONObject();
            json.put("user_id", userId);
            json.put("note_id", noteId);
            json.put("title", title);
            json.put("content", content);
            // nếu server chưa dùng thì có thể bỏ 3 field dưới
            json.put("is_bold", isBold);
            json.put("color", color);
            json.put("reminder_at", reminderAt);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(ApiConfig.SAVE_NOTE_URL)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(cb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void getNotes(int userId, Callback cb) {
        try {
            JSONObject json = new JSONObject();
            json.put("user_id", userId);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(ApiConfig.GET_NOTES_URL)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(cb);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}