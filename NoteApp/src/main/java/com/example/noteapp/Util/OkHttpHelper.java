package com.example.noteapp.Util;

import androidx.annotation.NonNull;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class OkHttpHelper {

    private static OkHttpClient client;

    // Khởi tạo OkHttpClient với timeout dài hơn
    static {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS) // Tăng connect timeout lên 30 giây
                .readTimeout(30, TimeUnit.SECONDS)    // Tăng read timeout lên 30 giây
                .writeTimeout(30, TimeUnit.SECONDS)   // Tăng write timeout lên 30 giây
                .build();
    }

    /**
     * Gửi một POST request đến server
     * @param url URL của API
     * @param requestBody Dữ liệu gửi đi
     * @param callback Xử lý kết quả trả về (thành công hoặc thất bại)
     */
    public static void post(String url, RequestBody requestBody, final ApiCallback callback) {
        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                // Xảy ra lỗi khi kết nối (ví dụ: timeout, không có mạng)
                if (callback != null) {
                    callback.onFailure(e.getMessage());
                }
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull okhttp3.Response response) throws IOException {
                // Nhận được phản hồi từ server
                if (callback != null) {
                    if (response.isSuccessful()) {
                        String responseBody = response.body().string();
                        callback.onSuccess(responseBody);
                    } else {
                        callback.onFailure("Lỗi server: " + response.code());
                    }
                }
            }
        });
    }

    // Interface để xử lý callback
    public interface ApiCallback {
        void onSuccess(String response);
        void onFailure(String errorMessage);
    }
}
    